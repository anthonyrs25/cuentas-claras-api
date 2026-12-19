INSERT INTO roles (nombre, descripcion) VALUES
                                            ('USUARIO', 'Gestiona exclusivamente su propia información financiera'),
                                            ('ADMIN',   'Administra usuarios, roles y auditoría, sin acceso a datos financieros ajenos');

INSERT INTO permisos (recurso, accion) VALUES
                                           ('cuentas', 'CREAR'), ('cuentas', 'LEER'), ('cuentas', 'ACTUALIZAR'), ('cuentas', 'ELIMINAR'),
                                           ('categorias', 'CREAR'), ('categorias', 'LEER'), ('categorias', 'ACTUALIZAR'), ('categorias', 'ELIMINAR'),
                                           ('movimientos', 'CREAR'), ('movimientos', 'LEER'), ('movimientos', 'ACTUALIZAR'),
                                           ('pagos_recurrentes', 'CREAR'), ('pagos_recurrentes', 'LEER'), ('pagos_recurrentes', 'ACTUALIZAR'),
                                           ('usuarios', 'LEER'), ('usuarios', 'ACTUALIZAR'),
                                           ('roles', 'LEER'),
                                           ('auditorias', 'LEER');

INSERT INTO roles_permisos (rol_id, permiso_id)
SELECT r.id, p.id
FROM roles r
         JOIN permisos p ON p.recurso IN ('cuentas', 'categorias', 'movimientos', 'pagos_recurrentes')
WHERE r.nombre = 'USUARIO';

INSERT INTO roles_permisos (rol_id, permiso_id)
SELECT r.id, p.id
FROM roles r
         JOIN permisos p ON p.recurso IN ('usuarios', 'roles', 'auditorias')
WHERE r.nombre = 'ADMIN';