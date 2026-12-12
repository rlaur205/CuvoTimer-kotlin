window.globalThis = window;
if (!Array.prototype.flatMap) {
  Array.prototype.flatMap = function (fn, thisArg) {
    return Array.prototype.concat.apply([], this.map(fn, thisArg));
  };
}
if (!Object.fromEntries) {
  Object.fromEntries = function (entries) {
    var result = {};
    for (var pair of entries) result[pair[0]] = pair[1];
    return result;
  };
}
if (!String.prototype.replaceAll) {
  String.prototype.replaceAll = function (search, value) { return this.split(search).join(value); };
}
globalThis.__enteroAleatorio = function () { return window.CuvoEngine.enteroAleatorio(); };
globalThis.__relojMonotono = function () { return performance.now(); };
