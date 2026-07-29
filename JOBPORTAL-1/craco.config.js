/**
 * CRACO — override leggeri di Create React App senza eject.
 *
 * In development CRA mostra SEMPRE l'overlay rosso "Uncaught runtime errors"
 * anche quando un Error Boundary ha già catturato l'errore.
 * Qui disattiviamo solo l'overlay runtime: restano console + fallback UI app.
 */
module.exports = {
  devServer: {
    client: {
      overlay: {
        // errori di runtime React (inclusi quelli già catturati dal Boundary)
        runtimeErrors: false,
        // errori di compilazione webpack: meglio lasciarli attivi
        errors: true,
        warnings: false,
      },
    },
  },
};
