import { randomScrambleForEvent } from "cubing/scramble";
import { setSearchDebug } from "cubing/search";

if (typeof window !== "undefined" && window.CuvoEngine) {
  setSearchDebug({ scramblePrefetchLevel: "none" });

  window.generarScramble = async (id, event) => {
    try {
      const moves = (await randomScrambleForEvent(event)).toString().replace(/\s+/g, " ").trim();
      if (!moves) throw new Error("Scramble vacío");
      window.CuvoEngine.resultado(id, moves, "");
    } catch (error) {
      window.CuvoEngine.resultado(id, "", String(error?.message || error));
    }
  };
  window.CuvoEngine.listo();
}
