import { Component, ElementRef, inject, viewChild } from '@angular/core';

// Hasta dónde se mueve la pupila sin salirse del ojo, en unidades del dibujo.
const MAX_X = 7;
const MAX_Y = 3;
// A esta distancia del cursor (en píxeles) la pupila ya llega al borde.
const REACH = 260;

/** Hacia dónde mira la pupila, según qué tan lejos está el cursor del centro del ojo. */
export function gaze(dx: number, dy: number): { x: number; y: number } {
  const distance = Math.hypot(dx, dy);
  if (distance === 0) {
    return { x: 0, y: 0 };
  }
  const strength = Math.min(1, distance / REACH);
  return { x: (dx / distance) * strength * MAX_X, y: (dy / distance) * strength * MAX_Y };
}

/** La "O" con el ojo que sigue el cursor. En el celular mira hacia donde tocas. */
@Component({
  selector: 'app-eye',
  template: `
    <svg #eye viewBox="24 24 60 60" aria-hidden="true">
      <g fill="currentColor" fill-rule="evenodd">
        <path d="M54,24a30,30 0 1,0 0,60a30,30 0 1,0 0,-60z M54,32a22,22 0 1,1 0,44a22,22 0 1,1 0,-44z" />
        <path d="M36,54Q54,35 72,54Q54,73 36,54z" />
      </g>
      <circle #pupil class="pupil" cx="54" cy="54" r="5.5" />
    </svg>
  `,
  styles: `
    :host {
      display: contents;
    }
    svg {
      width: 0.78em;
      height: 0.78em;
      margin-right: 0.06em;
      vertical-align: -0.07em;
    }
  `,
  host: {
    '(document:pointermove)': 'lookAt($event)',
    '(document:pointerdown)': 'lookAt($event)',
  },
})
export class Eye {
  private readonly eye = viewChild.required<ElementRef<SVGSVGElement>>('eye');
  private readonly pupil = viewChild.required<ElementRef<SVGCircleElement>>('pupil');
  private readonly still = inject(ElementRef).nativeElement.ownerDocument.defaultView?.matchMedia?.(
    '(prefers-reduced-motion: reduce)',
  );

  lookAt(event: PointerEvent): void {
    // Hay personas a las que el movimiento les molesta y lo desactivan en su sistema.
    if (this.still?.matches) {
      return;
    }
    const box = this.eye().nativeElement.getBoundingClientRect();
    const { x, y } = gaze(
      event.clientX - (box.left + box.width / 2),
      event.clientY - (box.top + box.height / 2),
    );
    this.pupil().nativeElement.style.translate = `${x.toFixed(2)}px ${y.toFixed(2)}px`;
  }
}
