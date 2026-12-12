// Visor estático con el mismo motor de SVG y definiciones de puzzles de Swift.
import { puzzles } from "cubing/puzzles";
import { ExperimentalSVGAnimator } from "cubing/twisty";

async function dibujar() {
  const solicitud = new URLSearchParams(location.search);
  const puzzle = puzzles[solicitud.get("puzzle")];
  const [modelo, svg] = await Promise.all([puzzle.kpuzzle(), puzzle.svg()]);
  const patron = modelo.defaultPattern().applyAlg(solicitud.get("mezcla"));
  const visor = new ExperimentalSVGAnimator(modelo, svg);
  visor.drawPattern(patron);
  const svgDibujado = visor.svgElement;
  svgDibujado.style.maxHeight = "none";
  document.body.appendChild(svgDibujado);

  // En WebView el alto CSS puede ser cero durante el primer layout de una hoja.
  let mostrado = false;
  function ajustar() {
    const alto = window.innerHeight;
    if (alto <= 0) return;
    svgDibujado.style.height = alto + "px";
    if (!mostrado) {
      mostrado = true;
      requestAnimationFrame(() => requestAnimationFrame(() => window.CuvoViewer.listo()));
    }
  }
  window.addEventListener("resize", ajustar);
  ajustar();
}

dibujar().catch(() => {
  // Android conserva el diagrama local cuando el visor no puede dibujar.
});
