import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { FormArray, FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CatalogosVenta, DatosVenta, LineaVenta, Venta, VentaService } from './venta.service';

@Component({
  selector: 'app-ventas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './ventas.component.html',
})
export class VentasComponent implements OnInit {
  private ventaService = inject(VentaService);
  private detectorCambios = inject(ChangeDetectorRef);

  listaVentas: Venta[] = [];
  catalogos: CatalogosVenta = { propietarios: [], productos: [] };
  ventaSeleccionada: Venta | null = null;
  formularioVenta = new FormGroup({
    idPropietario: new FormControl<number | null>(null),
    detalles: new FormArray([this.crearLinea()]),
  });

  get detalles() {
    return this.formularioVenta.controls.detalles;
  }

  get totalEstimado(): number {
    return this.detalles.controls.reduce((total, control) => {
      const linea = control.getRawValue();
      const producto = this.catalogos.productos.find(
        (item) => item.idProducto === linea.idProducto,
      );
      return total + (producto?.precio ?? 0) * (linea.cantidad ?? 0);
    }, 0);
  }

  agregarLinea(): void {
    this.detalles.push(this.crearLinea());
  }

  quitarLinea(indice: number): void {
    if (this.detalles.length > 1) {
      this.detalles.removeAt(indice);
    }
  }

  private crearLinea() {
    return new FormGroup({
      idProducto: new FormControl<number | null>(null, Validators.required),
      cantidad: new FormControl<number | null>(1, [
        Validators.required,
        Validators.min(1),
        Validators.max(2147483647),
        Validators.pattern(/^\d+$/),
      ]),
    });
  }

  estaCargando = false;
  estaGuardando = false;
  mensajeExito = '';
  mensajeError = '';

  ngOnInit(): void {
    this.cargarCatalogos();
    this.cargarVentas();
  }

  cargarCatalogos(): void {
    this.ventaService.obtenerCatalogos().subscribe({
      next: (catalogos) => {
        this.catalogos = catalogos;
        this.detectorCambios.detectChanges();
      },
      error: (error) => this.mostrarError(error, 'No fue posible cargar los catálogos de ventas.'),
    });
  }

  cargarVentas(): void {
    this.estaCargando = true;
    this.mensajeError = '';
    this.detectorCambios.detectChanges();

    this.ventaService.listarVentas().subscribe({
      next: (ventas) => {
        this.listaVentas = ventas;
        this.estaCargando = false;
        this.detectorCambios.detectChanges();
      },
      error: (error) => {
        this.estaCargando = false;
        this.mostrarError(error, 'No fue posible cargar las ventas.');
      },
    });
  }

  guardarVenta(): void {
    if (this.estaGuardando) {
      return;
    }
    const datosVenta: DatosVenta = {
      idPropietario: this.formularioVenta.controls.idPropietario.value,
    };
    if (!this.ventaSeleccionada) {
      const lineas: LineaVenta[] = [];
      this.detalles.markAllAsTouched();
      if (this.detalles.invalid) {
        this.mensajeError = 'Selecciona productos y cantidades válidas.';
        return;
      }
      for (const control of this.detalles.controls) {
        const { idProducto, cantidad } = control.getRawValue();
        const producto = this.catalogos.productos.find((item) => item.idProducto === idProducto);
        if (!producto || cantidad === null || cantidad > producto.stock) {
          this.mensajeError = 'Revisa el stock disponible y las cantidades.';
          return;
        }
        if (lineas.some((linea) => linea.idProducto === producto.idProducto)) {
          this.mensajeError = 'Agrega cada producto una sola vez.';
          return;
        }
        lineas.push({ idProducto: producto.idProducto, cantidad });
      }
      datosVenta.detalles = lineas;
    }

    this.estaGuardando = true;
    this.mensajeExito = '';
    this.mensajeError = '';
    const solicitud = this.ventaSeleccionada
      ? this.ventaService.actualizarVenta(this.ventaSeleccionada.idVenta, datosVenta)
      : this.ventaService.registrarVenta(datosVenta);

    solicitud.subscribe({
      next: () => {
        this.mensajeExito = this.ventaSeleccionada
          ? 'Venta actualizada correctamente.'
          : 'Venta registrada correctamente.';
        this.estaGuardando = false;
        this.cancelarEdicion();
        this.cargarVentas();
        this.cargarCatalogos();
      },
      error: (error) => {
        this.estaGuardando = false;
        this.mostrarError(error, 'No fue posible guardar la venta.');
      },
    });
  }

  editarVenta(venta: Venta): void {
    this.ventaSeleccionada = venta;
    this.formularioVenta.controls.idPropietario.setValue(venta.idPropietario);
    this.mensajeExito = '';
    this.mensajeError = '';
    this.detectorCambios.detectChanges();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  cancelarEdicion(): void {
    this.ventaSeleccionada = null;
    this.formularioVenta.controls.idPropietario.reset();
    this.detalles.clear();
    this.agregarLinea();
    this.detectorCambios.detectChanges();
  }

  anularVenta(venta: Venta): void {
    if (this.estaGuardando || !window.confirm('¿Anular la venta #' + venta.idVenta + '?')) {
      return;
    }
    this.estaGuardando = true;
    this.mensajeError = '';
    this.mensajeExito = '';
    this.ventaService.anularVenta(venta.idVenta).subscribe({
      next: () => {
        this.estaGuardando = false;
        this.mensajeExito = 'Venta anulada correctamente.';
        if (this.ventaSeleccionada?.idVenta === venta.idVenta) {
          this.cancelarEdicion();
        }
        this.cargarVentas();
        this.cargarCatalogos();
      },
      error: (error) => {
        this.estaGuardando = false;
        this.mostrarError(error, 'No fue posible anular la venta.');
      },
    });
  }

  private mostrarError(error: HttpErrorResponse, mensajePredeterminado: string): void {
    const respuesta = error.error as { error?: string; detail?: string } | null;
    this.mensajeError = respuesta?.detail || respuesta?.error || mensajePredeterminado;
    this.detectorCambios.detectChanges();
  }
}
