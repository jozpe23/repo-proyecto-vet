import { CommonModule } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { DatosVacunacion, Vacunacion, VacunacionService } from './vacunacion.service';
import { Mascota, MascotaService } from '../mascotas/mascota.service';
import { Vacuna, VacunaService } from '../vacunas/vacuna.service';

@Component({
  selector: 'app-vacunaciones',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './vacunaciones.component.html',
})
export class VacunacionesComponent implements OnInit {
  private servicio = inject(VacunacionService);
  private detectorCambios = inject(ChangeDetectorRef);
  private servicioMascota = inject(MascotaService);
  mascotas: Mascota[] = [];
  private servicioVacuna = inject(VacunaService);
  vacunas: Vacuna[] = [];
  registros: Vacunacion[] = [];
  estaGuardando = false;
  mensajeError = '';
  mensajeExito = '';
  filtroMascota = new FormControl<number | null>(null);

  get registrosVisibles(): Vacunacion[] {
    const idMascota = this.filtroMascota.value;
    return idMascota === null
      ? this.registros
      : this.registros.filter((registro) => registro.idMascota === idMascota);
  }

  formulario = new FormGroup({
    idMascota: new FormControl<number | null>(null, { validators: [Validators.required] }),
    idVacuna: new FormControl<number | null>(null, { validators: [Validators.required] }),
    fechaAplicacion: new FormControl<string>('', {
      nonNullable: true,
      validators: [Validators.required],
    }),
    proximaDosis: new FormControl<string | null>(null, { validators: [] }),
    lote: new FormControl<string | null>(null, { validators: [Validators.maxLength(100)] }),
    observaciones: new FormControl<string | null>(null, {
      validators: [Validators.maxLength(500)],
    }),
  });

  ngOnInit(): void {
    this.cargar();
    this.servicioMascota.listar().subscribe({
      next: (registros) => {
        this.mascotas = registros;
        this.detectorCambios.detectChanges();
      },
      error: (error) => this.mostrarError(error),
    });
    this.servicioVacuna.listar().subscribe({
      next: (registros) => {
        this.vacunas = registros;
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
    const { fechaAplicacion, proximaDosis } = this.formulario.getRawValue();
    if (proximaDosis && proximaDosis < fechaAplicacion) {
      this.mensajeError = 'La próxima dosis no puede ser anterior a la aplicación.';
      return;
    }
    this.estaGuardando = true;
    const datos: DatosVacunacion = this.formulario.getRawValue();
    const solicitud = this.servicio.registrar(datos);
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

  limpiarFormulario(): void {
    this.formulario.reset();
  }

  private mostrarError(error: HttpErrorResponse): void {
    this.mensajeError = error.error?.error || 'No fue posible completar la operación.';
    this.detectorCambios.detectChanges();
  }
}
