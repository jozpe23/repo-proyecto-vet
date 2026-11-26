import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatosPropietario, Propietario, PropietarioService } from './propietario.service';

@Component({
  selector: 'app-propietarios',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './propietarios.component.html',
})
export class PropietariosComponent implements OnInit {
  private servicio = inject(PropietarioService);
  private detectorCambios = inject(ChangeDetectorRef);
  registros: Propietario[] = [];
  seleccionado: Propietario | null = null;
  estaGuardando = false;
  mensajeError = '';
  mensajeExito = '';

  formulario = new FormGroup({
    nombre: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)],
    }),
    apellido: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)],
    }),
    documento: new FormControl<string | null>(null, { validators: [Validators.maxLength(20)] }),
    telefono: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(20)],
    }),
    correo: new FormControl<string | null>(null, {
      validators: [Validators.maxLength(100), Validators.email],
    }),
    direccion: new FormControl<string | null>(null, { validators: [Validators.maxLength(200)] }),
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
    const datos: DatosPropietario = this.formulario.getRawValue();
    const solicitud = this.seleccionado
      ? this.servicio.actualizar(this.seleccionado.idPropietario, datos)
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

  editar(registro: Propietario): void {
    this.seleccionado = registro;
    this.mensajeError = '';
    this.mensajeExito = '';
    this.formulario.reset(registro);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  eliminar(registro: Propietario): void {
    if (!window.confirm('¿Eliminar este registro?')) {
      return;
    }
    this.mensajeError = '';
    this.mensajeExito = '';
    this.servicio.eliminar(registro.idPropietario).subscribe({
      next: () => {
        if (this.seleccionado?.idPropietario === registro.idPropietario) {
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
