import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatosMascota, Mascota, MascotaService } from './mascota.service';
import { Propietario, PropietarioService } from '../propietarios/propietario.service';

@Component({
  selector: 'app-mascotas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './mascotas.component.html',
})
export class MascotasComponent implements OnInit {
  private servicio = inject(MascotaService);
  private detectorCambios = inject(ChangeDetectorRef);
  private servicioPropietario = inject(PropietarioService);
  propietarios: Propietario[] = [];
  registros: Mascota[] = [];
  seleccionado: Mascota | null = null;
  estaGuardando = false;
  mensajeError = '';
  mensajeExito = '';

  formulario = new FormGroup({
    nombre: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)],
    }),
    especie: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required, Validators.pattern(/\S/), Validators.maxLength(50)],
    }),
    raza: new FormControl<string | null>(null, { validators: [Validators.maxLength(100)] }),
    sexo: new FormControl<'MACHO' | 'HEMBRA' | null>(null, { validators: [] }),
    fechaNacimiento: new FormControl<string | null>(null, { validators: [] }),
    peso: new FormControl<number | null>(null, {
      validators: [
        Validators.min(0.01),
        Validators.max(9999.99),
        Validators.pattern(/^\d+(\.\d{1,2})?$/),
      ],
    }),
    estado: new FormControl<'ACTIVO' | 'INACTIVO'>('ACTIVO', {
      nonNullable: true,
      validators: [Validators.required],
    }),
    idPropietario: new FormControl<number | null>(null, { validators: [Validators.required] }),
  });

  ngOnInit(): void {
    this.cargar();
    this.servicioPropietario.listar().subscribe({
      next: (registros) => {
        this.propietarios = registros;
        this.detectorCambios.detectChanges();
      },
      error: (error) => this.mostrarError(error),
    });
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
    const datos: DatosMascota = this.formulario.getRawValue();
    const solicitud = this.seleccionado
      ? this.servicio.actualizar(this.seleccionado.idMascota, datos)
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

  editar(registro: Mascota): void {
    this.seleccionado = registro;
    this.mensajeError = '';
    this.mensajeExito = '';
    this.formulario.reset(registro);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  eliminar(registro: Mascota): void {
    if (!window.confirm('¿Eliminar este registro?')) {
      return;
    }
    this.mensajeError = '';
    this.mensajeExito = '';
    this.servicio.eliminar(registro.idMascota).subscribe({
      next: () => {
        if (this.seleccionado?.idMascota === registro.idMascota) {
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
