import { generateScramble } from "@cubesmith/scrambler";

// Called by the Android bridge once the packaged scripts have loaded.
window.generarScramble = async (id, event) => {
  try {
    const moves = event === "fto"
      ? globalThis.__generarFTO()
      : (await generateScramble(event)).moves;
    if (typeof moves !== "string" || !moves.trim()) throw new Error("Scramble vacío");
    window.CuvoEngine.resultado(id, moves.replace(/\s+/g, " ").trim(), "");
  } catch (error) {
    window.CuvoEngine.resultado(id, "", String(error?.message || error));
  }
};
window.CuvoEngine.listo();
