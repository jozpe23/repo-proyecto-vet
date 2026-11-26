import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatosProducto, Producto, ProductoService } from './producto.service';

@Component({
  selector: 'app-productos',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './productos.component.html',
})
export class ProductosComponent implements OnInit {
  private servicio = inject(ProductoService);
  private detectorCambios = inject(ChangeDetectorRef);
  registros: Producto[] = [];
  seleccionado: Producto | null = null;
  estaGuardando = false;
  mensajeError = '';
  mensajeExito = '';

  formulario = new FormGroup({
    codigo: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(30)],
    }),
    nombre: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(120)],
    }),
    descripcion: new FormControl<string | null>(null, { validators: [Validators.maxLength(300)] }),
    categoria: new FormControl<string | null>(null, { validators: [Validators.maxLength(80)] }),
    precio: new FormControl<number | null>(null, {
      validators: [
        Validators.required,
        Validators.min(0),
        Validators.max(99999999.99),
        Validators.pattern(/^\d+(\.\d{1,2})?$/),
      ],
    }),
    stock: new FormControl<number | null>(null, {
      validators: [
        Validators.required,
        Validators.min(0),
        Validators.max(2147483647),
        Validators.pattern(/^\d+$/),
      ],
    }),
    activo: new FormControl<boolean>(true, {
      nonNullable: true,
      validators: [Validators.required],
    }),
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.servicio.listar().subscribe({
      next: (registros) => {
        this.registros = registros;
        this.detectorCambios.detectChanges();
      },
      error: (error) => this.mostrarError(error),
    });
  }

  guardar(): void {
    this.mensajeError = '';
    this.mensajeExito = '';
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      this.mensajeError = 'Revisa los campos del formulario.';
      return;
    }
    this.estaGuardando = true;
    const datos: DatosProducto = this.formulario.getRawValue();
    const solicitud = this.seleccionado
      ? this.servicio.actualizar(this.seleccionado.idProducto, datos)
      : this.servicio.registrar(datos);
    solicitud.subscribe({
      next: () => {
        this.estaGuardando = false;
        this.mensajeExito = 'Registro guardado correctamente.';
        this.limpiarFormulario();
        this.cargar();
      },
      error: (error) => {
        this.estaGuardando = false;
        this.mostrarError(error);
      },
    });
  }

  editar(registro: Producto): void {
    this.seleccionado = registro;
    this.mensajeError = '';
    this.mensajeExito = '';
    this.formulario.reset(registro);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  eliminar(registro: Producto): void {
    if (!window.confirm('¿Eliminar este registro?')) {
      return;
    }
    this.mensajeError = '';
    this.mensajeExito = '';
    this.servicio.eliminar(registro.idProducto).subscribe({
      next: () => {
        if (this.seleccionado?.idProducto === registro.idProducto) {
          this.limpiarFormulario();
        }
        this.mensajeExito = 'Registro eliminado correctamente.';
        this.cargar();
        this.detectorCambios.detectChanges();
      },
      error: (error) => this.mostrarError(error),
    });
  }

  limpiarFormulario(): void {
    this.seleccionado = null;
    this.formulario.reset();
  }

  private mostrarError(error: HttpErrorResponse): void {
    this.mensajeError = error.error?.error || 'No fue posible completar la operación.';
    this.detectorCambios.detectChanges();
  }
}
