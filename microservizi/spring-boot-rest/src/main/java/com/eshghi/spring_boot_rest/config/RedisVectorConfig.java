package com.eshghi.spring_boot_rest.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;

import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;

/**
 * Redis Stack Vector Store (RediSearch HNSW + COSINE) per gli studenti.
 *
 * <p>Attivo solo se {@code app.student-vector.backend} è {@code redis} o {@code both}.
 * Con {@code pgvector} (default) non serve Redis in esecuzione.
 *
 * <pre>
 * docker compose up -d redis
 * # application.yaml → app.student-vector.backend: both   (o redis)
 * </pre>
 */
@Configuration
@EnableConfigurationProperties(StudentVectorProperties.class)
@ConditionalOnExpression(
        "'${app.student-vector.backend:pgvector}'.equalsIgnoreCase('redis') "
                + "|| '${app.student-vector.backend:pgvector}'.equalsIgnoreCase('both')")
public class RedisVectorConfig {

    @Bean
    public JedisConnectionFactory jedisConnectionFactory(
            @Value("${spring.data.redis.host:localhost}") String host,
            @Value("${spring.data.redis.port:6379}") int port) {
        RedisStandaloneConfiguration conf = new RedisStandaloneConfiguration(host, port);
        return new JedisConnectionFactory(conf);
    }

    @Bean
    public VectorStore studentVectorStore(
            JedisConnectionFactory jedisConnectionFactory,
            EmbeddingModel embeddingModel,
            @Value("${spring.ai.vectorstore.redis.index-name:student-index}") String indexName,
            @Value("${spring.ai.vectorstore.redis.prefix:student:}") String prefix,
            @Value("${spring.ai.vectorstore.redis.initialize-schema:true}") boolean initializeSchema) {

        String host = jedisConnectionFactory.getHostName();
        int port = jedisConnectionFactory.getPort();

        var clientConfig = DefaultJedisClientConfig.builder()
                .timeoutMillis(jedisConnectionFactory.getTimeout())
                .build();

        RedisClient redisClient = RedisClient.builder()
                .hostAndPort(host, port)
                .clientConfig(clientConfig)
                .build();

        return RedisVectorStore.builder(redisClient, embeddingModel)
                .indexName(indexName)
                .prefix(prefix)
                .initializeSchema(initializeSchema)
                // metadata usati in filter/search (opzionale ma utile)
                .metadataFields(
                        RedisVectorStore.MetadataField.numeric("rollNo"),
                        RedisVectorStore.MetadataField.tag("name"),
                        RedisVectorStore.MetadataField.numeric("marks"))
                .build();
    }
}
