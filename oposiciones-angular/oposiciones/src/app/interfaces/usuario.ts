export type RolUsuario = 'USER' | 'ADMIN';

/**
 * Representa la entidad Usuario recibida desde la API (DTO de respuesta).
 * Nota: Nunca se expone el campo password desde el backend por seguridad.
 */
export interface Usuario {
    id: number;
    nombre: string;
    email: string;
    rol: RolUsuario;
    activo: boolean;
    fechaAlta: string; // Serialización ISO-8601 de java.time.Instant
}

/**
 * Payload para el registro o creación de un nuevo Usuario.
 */
export interface UsuarioCreateRequest {
    nombre: string;
    email: string;
    password: string;
    rol?: RolUsuario;
    activo?: boolean;
}

/**
 * Payload para la actualización parcial o total de un Usuario existente.
 * La contraseña suele gestionarse en un endpoint dedicado o ser opcional.
 */
export interface UsuarioUpdateRequest {
    nombre?: string;
    email?: string;
    rol?: RolUsuario;
    activo?: boolean;
}

export interface PerfilUpdateRequest {
    nombre: string;
    email: string;
}

export interface PerfilUpdateResponse {
    usuario: Usuario;
    token: string;
}

export interface CambiarPasswordRequest {
    passwordActual: string;
    passwordNueva: string;
}