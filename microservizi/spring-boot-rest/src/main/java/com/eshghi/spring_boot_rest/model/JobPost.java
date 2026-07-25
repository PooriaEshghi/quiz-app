package com.eshghi.spring_boot_rest.model;



import java.util.List;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Component
@Scope("prototype")
@Entity
public class JobPost {

	@Id
	@GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
	private Integer postId;

	@Column(nullable = false)
	private String postProfile;

	 @Column(name = "post_description", nullable = false, length = 1000)
	private String postDesc;
	private Integer reqExperience;

	@ElementCollection
	private List<String> postTechStack;


}
