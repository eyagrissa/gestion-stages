import {
  Component,
  ElementRef,
  Input,
  OnDestroy,
  OnInit,
  ViewChild,
  inject,
  NgZone
} from '@angular/core';
import type * as THREE from 'three';

@Component({
  selector: 'app-ethereal-canvas',
  standalone: true,
  template: `<canvas #canvas class="ethereal-canvas" aria-hidden="true"></canvas>`,
  styles: [`
    :host {
      position: fixed;
      inset: 0;
      z-index: 0;
      pointer-events: none;
      overflow: hidden;
      display: block;
    }
    .ethereal-canvas {
      width: 100%;
      height: 100%;
      display: block;
    }
  `]
})
export class EtherealCanvasComponent implements OnInit, OnDestroy {
  @ViewChild('canvas', { static: true }) canvasRef!: ElementRef<HTMLCanvasElement>;
  @Input() intensity: 'hero' | 'ambient' = 'hero';

  private ngZone = inject(NgZone);
  private renderer: THREE.WebGLRenderer | null = null;
  private scene: THREE.Scene | null = null;
  private camera: THREE.OrthographicCamera | null = null;
  private material: THREE.ShaderMaterial | null = null;
  private geometry: THREE.PlaneGeometry | null = null;
  private animationId = 0;
  private resizeObserver: ResizeObserver | null = null;
  private targetScroll = 0;
  private currentScroll = 0;
  private destroyed = false;

  private readonly onScroll = () => {
    this.targetScroll = window.scrollY || document.documentElement.scrollTop || 0;
    this.scheduleRender();
  };

  ngOnInit(): void {
    this.ngZone.runOutsideAngular(() => {
      import('three')
        .then(three => {
          if (!this.destroyed) this.initThree(three);
        })
        .catch(error => console.error('Unable to load the StageFlow background renderer.', error));
    });
  }

  private initThree(THREE: typeof import('three')): void {
    const canvas = this.canvasRef?.nativeElement;
    if (!canvas) return;

    try {
      this.renderer = new THREE.WebGLRenderer({ canvas, alpha: true, antialias: false, powerPreference: 'low-power' });
    } catch {
      return;
    }

    const width = window.innerWidth || 1280;
    const height = window.innerHeight || 720;
    this.renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 1.25));
    this.renderer.setSize(width, height, false);

    this.scene = new THREE.Scene();
    this.camera = new THREE.OrthographicCamera(-1, 1, 1, -1, 0, 1);

    const isHero = this.intensity === 'hero';

    this.geometry = new THREE.PlaneGeometry(2, 2);
    this.material = new THREE.ShaderMaterial({
      uniforms: {
        uScroll: { value: 0 },
        uAspect: { value: width / Math.max(1, height) },
        uIntensity: { value: isHero ? 1.0 : 0.68 }
      },
      vertexShader: `
        varying vec2 vUv;
        void main() {
          vUv = uv;
          gl_Position = vec4(position, 1.0);
        }
      `,
      fragmentShader: `
        varying vec2 vUv;
        uniform float uScroll;
        uniform float uAspect;
        uniform float uIntensity;

        float wave(vec2 p, vec2 center, float radius) {
          vec2 d = (p - center) * vec2(uAspect, 1.0);
          return exp(-dot(d, d) / (radius * radius));
        }

        void main() {
          float s = uScroll * 0.00055;
          vec2 p = vUv;

          // Pastel rainbow palette
          vec3 base     = vec3(0.992, 0.976, 1.000);
          vec3 rose     = vec3(1.000, 0.792, 0.831);
          vec3 peach    = vec3(1.000, 0.839, 0.647);
          vec3 lemon    = vec3(0.992, 0.985, 0.745);
          vec3 mint     = vec3(0.722, 0.949, 0.902);
          vec3 sky      = vec3(0.741, 0.878, 0.996);
          vec3 lavender = vec3(0.878, 0.765, 0.988);

          // Scroll-reactive aurora ribbons (still until scrolled)
          float w1 = wave(p, vec2(0.16 + sin(s * 1.1) * 0.08, fract(0.86 - s * 0.35)), 0.46);
          float w2 = wave(p, vec2(0.84 - cos(s * 0.9) * 0.08, fract(0.78 - s * 0.28)), 0.48);
          float w3 = wave(p, vec2(0.52 + sin(s * 0.7) * 0.10, fract(0.52 - s * 0.22)), 0.52);
          float w4 = wave(p, vec2(0.24 + cos(s * 1.2) * 0.07, fract(0.22 - s * 0.30)), 0.45);
          float w5 = wave(p, vec2(0.80 - sin(s * 0.8) * 0.09, fract(0.16 - s * 0.25)), 0.48);
          float w6 = wave(p, vec2(0.45, fract(0.08 + s * 0.18)), 0.42);

          vec3 col = base;
          col = mix(col, rose,     w1 * 0.52 * uIntensity);
          col = mix(col, sky,      w2 * 0.54 * uIntensity);
          col = mix(col, lavender, w3 * 0.46 * uIntensity);
          col = mix(col, peach,    w4 * 0.44 * uIntensity);
          col = mix(col, mint,     w5 * 0.52 * uIntensity);
          col = mix(col, lemon,    w6 * 0.34 * uIntensity);

          gl_FragColor = vec4(col, 1.0);
        }
      `
    });

    const quad = new THREE.Mesh(this.geometry, this.material);
    this.scene.add(quad);

    window.addEventListener('scroll', this.onScroll, { passive: true });
    this.resizeObserver = new ResizeObserver(() => this.handleResize());
    this.resizeObserver.observe(document.documentElement);
    this.scheduleRender();
  }

  private scheduleRender(): void {
    if (this.animationId) return;

    this.animationId = requestAnimationFrame(() => {
      this.animationId = 0;
      const scrollDelta = this.targetScroll - this.currentScroll;
      this.currentScroll = Math.abs(scrollDelta) < 0.25
        ? this.targetScroll
        : this.currentScroll + scrollDelta * 0.09;

      if (this.material) {
        this.material.uniforms['uScroll'].value = this.currentScroll;
      }
      if (this.renderer && this.scene && this.camera) {
        this.renderer.render(this.scene, this.camera);
      }

      if (Math.abs(this.targetScroll - this.currentScroll) >= 0.25) {
        this.scheduleRender();
      }
    });
  }

  private handleResize(): void {
    if (!this.renderer || !this.material) return;
    const width = window.innerWidth || 1280;
    const height = window.innerHeight || 720;
    this.renderer.setSize(width, height, false);
    this.material.uniforms['uAspect'].value = width / Math.max(1, height);
    this.scheduleRender();
  }

  ngOnDestroy(): void {
    this.destroyed = true;
    cancelAnimationFrame(this.animationId);
    window.removeEventListener('scroll', this.onScroll);
    this.resizeObserver?.disconnect();
    this.geometry?.dispose();
    this.material?.dispose();
    this.renderer?.dispose();
  }
}
