import { linkParts } from './link-parts';

describe('linkParts', () => {
  it.each([
    ['https://www.bancolombia.com', 'www.bancolombia.com'],
    ['http://bancolombia.com@pagina-falsa.example', 'pagina-falsa.example'],
    ['http://bancolombia.com@192.168.0.5:8080/login', '192.168.0.5'],
    ['bit.ly/3abc', 'bit.ly'],
    ['https://evil.example/https://bancolombia.com', 'evil.example'],
    ['https://evil.example?x=@bancolombia.com', 'evil.example'],
    ['https://evil.example\\@bancolombia.com', 'evil.example'],
    ['http://[::1]:8080/x', '[::1]'],
  ])('en %s el sitio es %s', (url, host) => {
    const parts = linkParts(url);

    expect(parts.host).toBe(host);
    expect(parts.before + parts.host + parts.after).toBe(url);
  });
});
