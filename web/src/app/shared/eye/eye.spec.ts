import { TestBed } from '@angular/core/testing';
import { Eye, gaze } from './eye';

describe('gaze', () => {
  it('mira al centro si el cursor está encima', () => {
    expect(gaze(0, 0)).toEqual({ x: 0, y: 0 });
  });

  it('mira hacia el lado del cursor', () => {
    expect(gaze(100, 0).x).toBeGreaterThan(0);
    expect(gaze(-100, 0).x).toBeLessThan(0);
    expect(gaze(0, 100).y).toBeGreaterThan(0);
  });

  it('nunca se sale del ojo, por lejos que esté el cursor', () => {
    expect(gaze(5000, 0).x).toBe(7);
    expect(gaze(0, 5000).y).toBe(3);
  });
});

describe('Eye', () => {
  it('mueve la pupila cuando se mueve el cursor', async () => {
    const fixture = TestBed.createComponent(Eye);
    await fixture.whenStable();
    const lookAt = vi.spyOn(fixture.componentInstance, 'lookAt');

    document.dispatchEvent(new MouseEvent('pointermove', { clientX: 400, clientY: 200 }));

    expect(lookAt).toHaveBeenCalledOnce();
  });
});
