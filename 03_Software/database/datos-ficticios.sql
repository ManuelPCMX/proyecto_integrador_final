-- Datos ficticios equivalentes a la semilla de src/main/resources/semilla (generado con database/generar-datos-sql.py).
-- Las contraseñas de demostración del personal están documentadas en el Manual de Usuario; cámbielas antes de un uso real.
INSERT INTO empleado VALUES ('ana.barista', 'Ana Torres', 'BARISTA', 'pbkdf2$310000$rjMugTFnH0EC6xjIPSaoTw==$q9ZFuICWRsf6lOxHhWGJM47mxiEI86hLZKRXfN+yaxY=');
INSERT INTO empleado VALUES ('marta.gerente', 'Marta Ríos', 'GERENTE', 'pbkdf2$310000$CFwPu7TokR7yiT6w5Ke9ig==$DJmCVQfGWNnj7ZcyOQVsBiOVFbmZM2w+ec7TyPo2gwg=');
INSERT INTO cliente VALUES ('C-0001', 'Laura Gómez', 'laura.gomez@correo.mx', '5512345678', 'pbkdf2$310000$jDT0S8XUhT7vPpOW4KpNWg==$VRUdk7Tb5dx3uC+kZmLZO1DBVOpk4bxyA5+fnDAHSq4=', 1240);
INSERT INTO cliente VALUES ('C-0002', 'Diego Ramírez', 'diego.ramirez@correo.mx', '5522223333', 'pbkdf2$310000$wtLPdhDAYGXK3rm00qPksQ==$Lu95GlHN/izFJCMJmonfChsgJX2TuTQTOgtIkXoQlI4=', 310);
INSERT INTO cliente VALUES ('C-0003', 'Sofía Méndez', 'sofia.mendez@correo.mx', '5544445555', 'pbkdf2$310000$hZvNblyjDIQ53w1AKOxdbQ==$qPJCfs0oNc7p7aVtkSpm3TZbjXSTlJ7VMzpX0PaQkyY=', 40);
INSERT INTO producto VALUES ('B-01', 'Espresso', 'BEBIDA', 4500, TRUE);
INSERT INTO producto VALUES ('B-02', 'Americano', 'BEBIDA', 5000, TRUE);
INSERT INTO producto VALUES ('B-03', 'Latte de la casa', 'BEBIDA', 6800, TRUE);
INSERT INTO producto VALUES ('B-04', 'Cappuccino', 'BEBIDA', 6500, TRUE);
INSERT INTO producto VALUES ('B-05', 'Flat white', 'BEBIDA', 6200, TRUE);
INSERT INTO producto VALUES ('B-06', 'Chai latte', 'BEBIDA', 7000, TRUE);
INSERT INTO producto VALUES ('B-07', 'Cold brew', 'BEBIDA', 7200, TRUE);
INSERT INTO producto VALUES ('B-08', 'Mocha', 'BEBIDA', 7500, FALSE);
INSERT INTO producto VALUES ('A-01', 'Croissant de mantequilla', 'ALIMENTO', 4500, TRUE);
INSERT INTO producto VALUES ('A-02', 'Sándwich mediterráneo', 'ALIMENTO', 11500, TRUE);
INSERT INTO producto VALUES ('A-03', 'Sándwich de vegetales', 'ALIMENTO', 10500, TRUE);
INSERT INTO producto VALUES ('A-04', 'Brownie de chocolate', 'ALIMENTO', 4800, TRUE);
INSERT INTO extra VALUES ('SHOT_EXTRA', 1200);
INSERT INTO extra VALUES ('LECHE_AVENA', 1000);
INSERT INTO extra VALUES ('JARABE_VAINILLA', 800);
INSERT INTO extra VALUES ('CREMA_BATIDA', 900);
