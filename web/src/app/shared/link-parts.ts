export interface LinkParts {
  before: string;
  host: string;
  after: string;
}

/**
 * Separa un enlace para resaltar el sitio al que de verdad lleva.
 * Trabaja sobre el texto tal como llegó, así que las tres partes juntas siempre dan el enlace original.
 */
export function linkParts(url: string): LinkParts {
  const scheme = url.match(/^\s*[a-z][a-z0-9+.-]*:\/\//i)?.[0] ?? '';
  const rest = url.slice(scheme.length);

  // El sitio termina en la primera /, ?, # o \ (el navegador lee \ como /).
  const end = rest.search(/[/?#\\]/);
  const authority = end === -1 ? rest : rest.slice(0, end);

  // Todo lo que va antes de la última @ es un usuario, no el sitio. Ese es el truco de la @.
  const hostStart = authority.lastIndexOf('@') + 1;
  const host = authority.slice(hostStart).replace(/:\d*$/, '');

  const from = scheme.length + hostStart;
  return { before: url.slice(0, from), host, after: url.slice(from + host.length) };
}
