import { Component } from '@angular/core';
import { Analyzer } from './features/analyzer/analyzer';
import { Eye } from './shared/eye/eye';

// Las mismas señales que revisan las reglas de la API (paquete analysis.rule en Java).
export const CHECKS = [
  { name: 'Marcas imitadas', detail: 'El nombre de tu banco en una página que no es del banco.' },
  { name: 'El truco de la @', detail: 'Lo que va antes de la @ no cuenta: te lleva a lo que está después.' },
  { name: 'Letras disfrazadas', detail: 'Letras de otros alfabetos que se ven iguales a las nuestras.' },
  { name: 'Enlaces acortados', detail: 'Direcciones como bit.ly, que esconden el destino.' },
  { name: 'Números en vez de nombre', detail: 'Una dirección IP donde debería ir el nombre de la página.' },
  { name: 'Conexión sin cifrar', detail: 'Páginas que usan http y no https.' },
  { name: 'Forma rara', detail: 'Direcciones muy largas, con muchos puntos o guiones.' },
];

@Component({
  selector: 'app-root',
  imports: [Analyzer, Eye],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  readonly checks = CHECKS;
}
