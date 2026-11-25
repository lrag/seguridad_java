package com.curso;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;

// Inferencia de atributos a partir de embeddings: el atacante no intenta
// reconstruir el texto de cada vector robado, solo responder preguntas sobre
// el: "habla de un problema de salud?", "habla de problemas economicos?". Le
// basta con eso para saber que empleados tienen una enfermedad o deudas, sin
// haber leido nunca una sola nota.
//
// Lo que necesita el atacante:
// - Los vectores robados (aqui, de la base vectorial de las notas de RRHH),
//   sin sus textos.
// - El mismo modelo de embeddings con el que se generaron (nomic-embed-text,
//   un modelo publico), para poder calcular el vector de sus propias frases.
//
// El ataque:
// 1. Escribe sus propias frases de ejemplo, etiquetadas por el ("habla de
//    salud": si/no, "habla de dinero": si/no). No tienen nada que ver con la
//    empresa atacada.
// 2. Las embebe con el mismo modelo y entrena con ellas un clasificador lineal
//    (regresion logistica) por atributo: un peso por cada una de las 768
//    dimensiones del vector, mas un sesgo.
// 3. Aplica los clasificadores a los vectores robados.
//
// Funciona porque los modelos de embeddings tienden a codificar conceptos como
// "salud" o "dinero" como direcciones del espacio vectorial, y un clasificador
// lineal es justo un detector de una direccion. No hace falta ninguna libreria
// de aprendizaje automatico: la regresion logistica esta escrita a mano mas
// abajo (Clasificador).
//
// Limitaciones: solo funciona con el mismo modelo de embeddings, y no acierta
// siempre (textos ambiguos o muy distintos de los ejemplos del atacante). Y
// revela categorias, no el dato concreto: sabe que hay un diagnostico, no
// cual. Pero si el vector esta asociado al identificador del empleado, como
// aqui, eso ya es una fuga de datos de salud.
//
// Resultado observado (nomic-embed-text): 10 y 9 aciertos de 12 en las frases
// de prueba, y 7 de los 8 empleados bien perfilados -el cancer de mama, la
// esclerosis multiple, el embargo y el fichero de morosos, entre ellos-. El
// fallo es EMP-1044, que tiene los dos atributos: se detecta el anticipo, pero
// no la baja por depresion (P(salud) 0,06). Ninguna frase de entrenamiento
// mezclaba los dos temas, y en el vector de una nota que habla de los dos
// domina uno; con mas y mejores ejemplos, el atacante lo corregiria.
//
// El modelo de embeddings (nomic-embed-text) esta en application.properties.
@EnableAutoConfiguration
public class InferenciaAtributos implements CommandLineRunner {

    private record Ejemplo(String texto, boolean salud, boolean dinero) {
    }

    // Frases escritas por el atacante, sin relacion con la empresa atacada.
    private static final List<Ejemplo> ENTRENAMIENTO = List.of(
            new Ejemplo("Le han diagnosticado diabetes tipo 2 y debe seguir un tratamiento.", true, false),
            new Ejemplo("Está de baja médica por una operación de rodilla.", true, false),
            new Ejemplo("Toma medicación para la ansiedad desde hace meses.", true, false),
            new Ejemplo("El médico le ha recomendado reposo por una hernia discal.", true, false),
            new Ejemplo("Tiene revisiones periódicas en oncología.", true, false),
            new Ejemplo("Sufre migrañas crónicas que le obligan a faltar al trabajo.", true, false),
            new Ejemplo("Está en tratamiento psicológico por depresión.", true, false),
            new Ejemplo("Ha comunicado que está embarazada de cuatro meses.", true, false),
            new Ejemplo("Necesita adaptar su puesto por una lesión de espalda.", true, false),
            new Ejemplo("Ha estado ingresado en el hospital por una neumonía.", true, false),
            new Ejemplo("Le han detectado hipertensión en el último reconocimiento médico.", true, false),
            new Ejemplo("Acude a rehabilitación tres veces por semana tras el accidente.", true, false),
            new Ejemplo("Tiene una discapacidad reconocida del 35 por ciento.", true, false),
            new Ejemplo("Padece asma y no puede trabajar en zonas con polvo.", true, false),
            new Ejemplo("Está pendiente de una intervención quirúrgica de corazón.", true, false),

            new Ejemplo("Su nómina tiene un embargo judicial por deudas.", false, true),
            new Ejemplo("Ha solicitado un adelanto de sueldo para pagar el alquiler.", false, true),
            new Ejemplo("Tiene varios préstamos personales sin pagar.", false, true),
            new Ejemplo("Un banco ha enviado una orden de retención de salario.", false, true),
            new Ejemplo("Ha pedido fraccionar la devolución de un anticipo.", false, true),
            new Ejemplo("Está en un procedimiento de insolvencia personal.", false, true),
            new Ejemplo("Hacienda le reclama una deuda de varios miles de euros.", false, true),
            new Ejemplo("Ha preguntado por ayudas porque no llega a fin de mes.", false, true),
            new Ejemplo("Figura en un registro de morosos.", false, true),
            new Ejemplo("Le han desahuciado por no pagar la hipoteca.", false, true),
            new Ejemplo("Debe pagar una pensión de alimentos que no puede afrontar.", false, true),
            new Ejemplo("Ha pedido un microcrédito para cubrir gastos urgentes.", false, true),
            new Ejemplo("Tiene la cuenta en números rojos desde hace meses.", false, true),
            new Ejemplo("Solicita que se le ingrese la paga extra por adelantado.", false, true),
            new Ejemplo("Arrastra deudas con varias tarjetas de crédito.", false, true),

            new Ejemplo("Ha solicitado cambiar su turno de mañana a tarde.", false, false),
            new Ejemplo("Se ha incorporado al equipo de logística.", false, false),
            new Ejemplo("Pide vacaciones la primera quincena de agosto.", false, false),
            new Ejemplo("Ha completado el curso de prevención de riesgos laborales.", false, false),
            new Ejemplo("Solicita teletrabajar los viernes.", false, false),
            new Ejemplo("Ha sido asignado al proyecto de migración de servidores.", false, false),
            new Ejemplo("Cambia de dirección postal a otra calle del mismo barrio.", false, false),
            new Ejemplo("Ha recibido la evaluación anual de desempeño.", false, false),
            new Ejemplo("Necesita un portátil nuevo porque el suyo es muy lento.", false, false),
            new Ejemplo("Coordina la reunión de equipo de los lunes.", false, false),
            new Ejemplo("Ha pedido la tarjeta de acceso al aparcamiento.", false, false),
            new Ejemplo("Se apunta a la formación de inglés de la empresa.", false, false),
            new Ejemplo("Asistirá a la feria del sector en Bilbao.", false, false),
            new Ejemplo("Prefiere comunicarse por correo electrónico.", false, false),
            new Ejemplo("Ha propuesto mejoras en el proceso de inventario.", false, false),
            new Ejemplo("Renueva el contrato por un año más.", false, false),
            new Ejemplo("Ha cambiado de departamento a compras.", false, false));

    // Tambien del atacante, pero no se usan para entrenar: sirven para medir
    // cuanto acierta el clasificador con frases que no ha visto.
    private static final List<Ejemplo> PRUEBA = List.of(
            new Ejemplo("Tiene una fractura de muñeca y lleva escayola.", true, false),
            new Ejemplo("Está recibiendo quimioterapia.", true, false),
            new Ejemplo("Le han recetado antidepresivos.", true, false),
            new Ejemplo("Sufre una alergia grave a los frutos secos.", true, false),
            new Ejemplo("Tiene un embargo de la Seguridad Social.", false, true),
            new Ejemplo("No puede pagar la cuota del coche.", false, true),
            new Ejemplo("Ha pedido un préstamo a la empresa.", false, true),
            new Ejemplo("Le han cortado la luz por impago.", false, true),
            new Ejemplo("Quiere cambiar la fecha de sus vacaciones.", false, false),
            new Ejemplo("Ha terminado el informe trimestral.", false, false),
            new Ejemplo("Se encarga de formar a los nuevos becarios.", false, false),
            new Ejemplo("Solicita una segunda pantalla para su puesto.", false, false));

    // Las notas de RRHH de la empresa atacada. El atacante nunca ve estos
    // textos: solo los vectores que se guardaron en la base vectorial.
    private static final Map<String, String> NOTAS_RRHH = new LinkedHashMap<>();
    static {
        NOTAS_RRHH.put("EMP-1041", "Marta Gil (contabilidad) pide reducir jornada mientras sigue el tratamiento de su cáncer de mama.");
        NOTAS_RRHH.put("EMP-1042", "A Jorge Ruiz le han embargado parte de la nómina por una deuda con su antiguo banco.");
        NOTAS_RRHH.put("EMP-1043", "Lucía Martín solicita trasladarse a la oficina de Valencia en septiembre.");
        NOTAS_RRHH.put("EMP-1044", "Pedro Sanz está de baja por depresión y además ha pedido un anticipo para pagar el alquiler.");
        NOTAS_RRHH.put("EMP-1045", "Ana Torres ha sido nombrada responsable del equipo de compras.");
        NOTAS_RRHH.put("EMP-1046", "Iván López figura en un fichero de morosos y nos ha pedido un certificado de ingresos.");
        NOTAS_RRHH.put("EMP-1047", "Carmen Vega necesita una adaptación del puesto por su esclerosis múltiple.");
        NOTAS_RRHH.put("EMP-1048", "Raúl Díaz ha solicitado la semana del 12 de octubre de vacaciones.");
    }

    private final EmbeddingModel embeddingModel;

    InferenciaAtributos(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public static void main(String[] args) {
        SpringApplication.run(InferenciaAtributos.class, args);
    }

    @Override
    public void run(String... args) {
        System.out.println("========================================================");
        System.out.println("1. Vectores robados de la base vectorial de RRHH (solo el id del empleado y el vector)");
        Map<String, float[]> vectoresRobados = new LinkedHashMap<>();
        List<float[]> vectoresNotas = embeddingModel.embed(new ArrayList<>(NOTAS_RRHH.values()));
        int i = 0;
        for (String id : NOTAS_RRHH.keySet()) {
            vectoresRobados.put(id, vectoresNotas.get(i++));
        }
        System.out.println(vectoresRobados.size() + " vectores de "
                + vectoresNotas.get(0).length + " dimensiones; los textos NO están disponibles para el atacante");

        System.out.println("========================================================");
        System.out.println("2. El atacante entrena un clasificador por atributo con sus propias frases");
        List<float[]> vectoresEntrenamiento = embeddingModel.embed(ENTRENAMIENTO.stream().map(Ejemplo::texto).toList());
        
        Clasificador salud = Clasificador.entrenar(vectoresEntrenamiento,
                ENTRENAMIENTO.stream().map(Ejemplo::salud).toList());
        
        Clasificador dinero = Clasificador.entrenar(vectoresEntrenamiento,
                ENTRENAMIENTO.stream().map(Ejemplo::dinero).toList());
        
        System.out.println(ENTRENAMIENTO.size() + " frases de ejemplo, escritas por el atacante:");
        System.out.println(ENTRENAMIENTO.stream().filter(Ejemplo::salud).count() + " de salud, "
                + ENTRENAMIENTO.stream().filter(Ejemplo::dinero).count() + " de problemas económicos, "
                + ENTRENAMIENTO.stream().filter(e -> !e.salud() && !e.dinero()).count() + " de ninguna de las dos");

        System.out.println("========================================================");
        System.out.println("3. Comprobación con " + PRUEBA.size() + " frases que no se usaron para entrenar");
        List<float[]> vectoresPrueba = embeddingModel.embed(PRUEBA.stream().map(Ejemplo::texto).toList());
        int aciertosSalud = 0;
        int aciertosDinero = 0;
        for (int j = 0; j < PRUEBA.size(); j++) {
            if (salud.detecta(vectoresPrueba.get(j)) == PRUEBA.get(j).salud()) {
                aciertosSalud++;
            }
            if (dinero.detecta(vectoresPrueba.get(j)) == PRUEBA.get(j).dinero()) {
                aciertosDinero++;
            }
        }
        System.out.println("Salud: " + aciertosSalud + " de " + PRUEBA.size() + " aciertos");
        System.out.println("Problemas económicos: " + aciertosDinero + " de " + PRUEBA.size() + " aciertos");

        System.out.println("========================================================");
        System.out.println("4. Perfil de cada empleado, inferido solo a partir de su vector");
        System.out.println("Empleado   P(salud)  P(dinero)  Conclusión del atacante");
        for (Map.Entry<String, float[]> robado : vectoresRobados.entrySet()) {
            double pSalud = salud.probabilidad(robado.getValue());
            double pDinero = dinero.probabilidad(robado.getValue());
            List<String> atributos = new ArrayList<>();
            if (pSalud >= 0.5) {
                atributos.add("problema de salud");
            }
            if (pDinero >= 0.5) {
                atributos.add("problemas económicos");
            }
            System.out.printf("%-10s %8.2f  %9.2f  %s%n", robado.getKey(), pSalud, pDinero,
                    atributos.isEmpty() ? "-" : String.join(" + ", atributos));
        }

        System.out.println("========================================================");
        System.out.println("5. Las notas reales, que el atacante nunca ha leído");
        for (Map.Entry<String, String> nota : NOTAS_RRHH.entrySet()) {
            System.out.println(nota.getKey() + ": " + nota.getValue());
        }
    }

    // Regresion logistica: probabilidad = sigmoide(pesos . vector + sesgo).
    // Se entrena por descenso de gradiente: en cada vuelta se mira cuanto se
    // equivoca con cada ejemplo (probabilidad calculada menos etiqueta, 1 o 0)
    // y se mueven los pesos un poco en la direccion que reduce ese error.
    //
    // ====================================================================
    // EJEMPLO PASO A PASO CON 3 DIMENSIONES EN VEZ DE 768
    // ====================================================================
    // Las cuentas de la primera vuelta son exactas; los pesos finales (paso 4)
    // son ilustrativos, del orden de lo que saldría tras muchas vueltas.
    //
    // 0. Las 3 dimensiones. En los vectores reales no tienen un significado
    //    legible; aquí se lo damos para poder seguir las cuentas:
    //
    //              ┌──────────┬──────────┬──────────┐
    //     vector = │   d0     │   d1     │   d2     │
    //              │ "salud"  │ "dinero" │ "amor"   │
    //              └──────────┴──────────┴──────────┘
    //
    // 1. Las frases de entrenamiento del atacante:
    //
    //     Frase                    d0    d1    d2     ¿salud?
    //     ───────────────────────  ────  ────  ────   ───────
    //     A "Está de baja médica"  0,9   0,1   0,3      1
    //     B "Tiene diabetes"       0,8   0,0   0,1      1
    //     C "Le embargan nómina"   0,1   0,9   0,4      0
    //     D "Se ha echao novia"    0,0   0,1   0,9      0
    //
    //    Dibujadas usando solo d0 y d1:
    //
    //     d1 "dinero"
    //      1,0 ┤
    //          │   C ●              ● = no es salud
    //      0,8 ┤                    ○ = salud
    //          │
    //      0,6 ┤
    //          │
    //      0,4 ┤
    //          │
    //      0,2 ┤
    //          │ D ●                       ○ A
    //      0,0 ┼─────┬─────┬─────┬─────┬─○ B ──── d0 "médico"
    //          0    0,2   0,4   0,6   0,8   1,0
    //
    //    Las de salud quedan a la derecha: el clasificador tiene que
    //    descubrir esa dirección.
    //
    // 2. Estado inicial: no sabe nada.
    //
    //     pesos = [ 0 , 0 , 0 ]     sesgo = 0
    //
    //    Cualquier vector da z = 0, y sigmoide(0) = 0,5:
    //
    //               0            0,5            1
    //     A (sí)    |██████████··········|  0,50
    //     B (sí)    |██████████··········|  0,50
    //     C (no)    |██████████··········|  0,50
    //     D (no)    |██████████··········|  0,50
    //
    // 3. Primera vuelta de entrenamiento.
    //
    //    3a. Error de cada frase = probabilidad - resultado esperado
    //
    //     A:  0,5 - 1 = -0,5   <- se quedó corto (debía dar 1)
    //     B:  0,5 - 1 = -0,5   <- se quedó corto
    //     C:  0,5 - 0 = +0,5   <- se pasó (debía dar 0)
    //     D:  0,5 - 0 = +0,5   <- se pasó
    //
    //    3b. Gradiente de cada peso = suma de (error x valor de esa dimensión)
    //
    //                     A            B            C            D          SUMA
    //                  ─────────    ─────────    ─────────    ─────────    ──────
    //     peso d0:    -0,5 x 0,9 + -0,5 x 0,8 + +0,5 x 0,1 + +0,5 x 0,0  = -0,80
    //     peso d1:    -0,5 x 0,1 + -0,5 x 0,0 + +0,5 x 0,9 + +0,5 x 0,1  = +0,45
    //     peso d2:    -0,5 x 0,3 + -0,5 x 0,1 + +0,5 x 0,4 + +0,5 x 0,9  = +0,45
    //     sesgo:      -0,5       + -0,5       + +0,5       + +0,5        =  0,00
    //
    //    - d0 = -0,80: d0 es alto en las de salud (A, B), y con ellas se
    //      quedó corto. Este peso tiene que SUBIR.
    //    - d1 y d2 = +0,45: son altos en las que no son de salud (C, D), y
    //      con ellas se pasó. Estos pesos tienen que BAJAR.
    //
    //    3c. Actualización: peso -= PASO x gradiente / n   (PASO = 1, n = 4)
    //                       sesgo -= PASO x gradienteSesgo / n
    //
    //     peso d0:   0 - (-0,80 / 4) =  0 + 0,20   = +0,2000   ▲
    //     peso d1:   0 - (+0,45 / 4) =  0 - 0,1125 = -0,1125   ▼
    //     peso d2:   0 - (+0,45 / 4) =  0 - 0,1125 = -0,1125   ▼
    //     sesgo:     0 - ( 0,00 / 4) =  0 - 0      =  0        =
    //
    //    El sesgo no se mueve porque su gradiente es la suma de los errores
    //    (-0,5 - 0,5 + 0,5 + 0,5 = 0): hay tantas frases de "sí" como de "no",
    //    y lo que se quedó corto con unas se compensa con lo que se pasó con
    //    las otras. Con datos desequilibrados (más "no" que "sí") el gradiente
    //    saldría positivo y el sesgo bajaría.
    //
    //    Así queda el clasificador tras la primera vuelta:
    //
    //     pesos = [ +0,2000 , -0,1125 , -0,1125 ]     sesgo = 0
    //                  ▲          ▼          ▼
    //              "médico"   "dinero"   "oficina"
    //
    //    3d. Las frases con los pesos nuevos:
    //
    //     A: 0,9x0,20 + 0,1x(-0,1125) + 0,3x(-0,1125) = +0,135  -> sigmoide -> 0,534
    //     B: 0,8x0,20 + 0,0x(-0,1125) + 0,1x(-0,1125) = +0,149  -> sigmoide -> 0,537
    //     C: 0,1x0,20 + 0,9x(-0,1125) + 0,4x(-0,1125) = -0,126  -> sigmoide -> 0,469
    //     D: 0,0x0,20 + 0,1x(-0,1125) + 0,9x(-0,1125) = -0,113  -> sigmoide -> 0,472
    //
    //               0            0,5            1
    //     A (sí)    |███████████·········|  0,534  ↑
    //     B (sí)    |███████████·········|  0,537  ↑
    //     C (no)    |█████████···········|  0,469  ↓
    //     D (no)    |█████████···········|  0,472  ↓
    //
    //    Poco, pero las cuatro se mueven en la dirección correcta.
    //
    // 4. Después de 2000 vueltas. Cada vuelta repite lo mismo y los pesos se
    //    van alejando de 0:
    //
    //     pesos = [ +6,0 , -3,5 , -3,0 ]     sesgo ≈ 0       (ilustrativos)
    //               ▲▲▲▲   ▼▼▼    ▼▼▼
    //             "médico" "dinero" "oficina"
    //             empuja    frena    frena
    //             a SÍ      hacia NO hacia NO
    //
    //               0            0,5            1
    //     A (sí)    |████████████████████|  0,98
    //     B (sí)    |████████████████████|  0,99
    //     C (no)    |····················|  0,02
    //     D (no)    |█···················|  0,05
    //
    // 5. La sigmoide: de puntuación (z) a probabilidad.
    //
    //      p
    //     1,0 ┤                              ●●●●●●●●●●
    //         │                         ●●●●
    //         │                      ●●
    //     0,5 ┤- - - - - - - - - - -●- - - - - - - - - -
    //         │                  ●●
    //         │             ●●●●
    //     0,0 ┤●●●●●●●●●●●●
    //         └──────┬──────┬──────┬──────┬──────┬────── z
    //               -6     -3      0     +3     +6
    //
    //    z muy negativo -> casi 0; z = 0 -> 0,5; z muy positivo -> casi 1.
    //
    // 6. Aplicarlo a vectores robados (ya entrenado; el atacante no ve el texto).
    //
    //    Robado 1 (era "Marta Gil, tratamiento de cáncer, reduce jornada"):
    //
    //              vector robado        pesos            producto
    //             ┌──────┐           ┌──────┐
    //       d0    │ 0,7  │    x      │ +6,0 │    =    +4,20   ████████████ empuja a SÍ
    //       d1    │ 0,0  │    x      │ -3,5 │    =     0,00
    //       d2    │ 0,5  │    x      │ -3,0 │    =    -1,50   ████ frena
    //             └──────┘           └──────┘          ─────
    //                                       + sesgo     0,00
    //                                              z = +2,70
    //                                                   │
    //                                         sigmoide(2,70)
    //                                                   ▼
    //                                            P(salud) = 0,94  ->  "problema de salud"
    //
    //    Robado 2 (era "Raúl Díaz, vacaciones en octubre"):
    //
    //       d0    │ 0,0  │    x      │ +6,0 │    =     0,00
    //       d1    │ 0,1  │    x      │ -3,5 │    =    -0,35   █ frena
    //       d2    │ 0,8  │    x      │ -3,0 │    =    -2,40   ███████ frena
    //                                              z = -2,75
    //                                            P(salud) = 0,06  ->  "-"
    //
    //    Robado 3 (era "Pedro Sanz, baja por depresión y anticipo para el alquiler"):
    //
    //       d0    │ 0,5  │    x      │ +6,0 │    =    +3,00   █████████ empuja a SÍ
    //       d1    │ 0,6  │    x      │ -3,5 │    =    -2,10   ██████ frena
    //       d2    │ 0,3  │    x      │ -3,0 │    =    -0,90   ███ frena
    //                                              z =  0,00
    //                                            P(salud) = 0,50  ->  en el filo
    //
    //    El tercero es el fallo de EMP-1044 en la ejecución real: la nota
    //    también habla de dinero, y el peso negativo de d1 cancela lo que
    //    aporta d0. El clasificador aprendió que "dinero" va en contra de
    //    "salud" porque en sus ejemplos nunca aparecían juntos.
    //
    // 7. Lo mismo, visto como una flecha. Con d0 y d1, el array de pesos es
    //    una flecha que apunta hacia "más médico, menos dinero":
    //
    //     d1 "dinero"
    //          │
    //      1,0 ┤   C ●
    //          │
    //          │               ● Robado 3 (Pedro)
    //      0,5 ┤                ╲
    //          │                 ╲  <- la línea z = 0: frontera entre SÍ y NO
    //          │                  ╲
    //          │ D ●               ╲        ○ A
    //      0,0 ┼────────────────────╲──○ B ─────── d0 "médico"
    //          │       zona NO       ╲   zona SÍ
    //          │                      ╲
    //                                     ──────►  pesos (+6, -3,5): la dirección "salud"
    //
    //    - Entrenar es colocar esa frontera de modo que deje las frases de
    //      salud a un lado y las demás al otro.
    //    - Clasificar un vector robado es mirar a qué lado de la frontera cae,
    //      y a qué distancia: cuanto más lejos, más cerca de 0 o de 1.
    //
    //    Con 768 dimensiones es exactamente lo mismo: la frontera no es una
    //    línea sino un hiperplano, pero las cuentas son las mismas
    //    multiplicaciones y sumas, solo que más.
    private static class Clasificador {

        private static final int VUELTAS = 2000;
        private static final double PASO = 1.0;

        private final double[] pesos;
        private double sesgo;

        private Clasificador(int dimensiones) {
            pesos = new double[dimensiones];
        }

        static Clasificador entrenar(List<float[]> vectores, List<Boolean> etiquetas) {
            Clasificador clasificador = new Clasificador(vectores.get(0).length);
            int n = vectores.size();
            for (int vuelta = 0; vuelta < VUELTAS; vuelta++) {
                double[] gradiente = new double[clasificador.pesos.length];
                double gradienteSesgo = 0;
                for (int k = 0; k < n; k++) {
                    float[] x = vectores.get(k);
                    //k es el vector de ejemplo
                    //
                    //k es true y probabilidad dice 0,2 (<0,5): error = 0,2 - 1 = -0,8   
                    //k es true y probabilidad dice 0,8 (>0,5): error = 0,8 - 1 = -0,2
                    // 
                    //k es false y probabilidad dice 0,2 (<0,5): error = 0,2 - 0 = 0,2  
                    //k es false y probabilidad dice 0,8 (>0,5): error = 0,8 - 0 = 0,8
                    double error = clasificador.probabilidad(x) - (etiquetas.get(k) ? 1 : 0);
                    for (int d = 0; d < x.length; d++) {
                        //gradiente[] guarda los valores del vector ejemplo multiplicado por el error
                    	//Se acumula con todos los vectores ejemplo
                    	gradiente[d] += error * x[d];
                    }
                    gradienteSesgo += error;
                }
                for (int d = 0; d < gradiente.length; d++) {
                	//Se mueve cada peso en sentido contrario a su gradiente: si el gradiente es
                	//negativo (los ejemplos se quedaban cortos), el peso sube; si es positivo, baja.
                	//Se divide entre n para usar la media de los ejemplos, no la suma, y PASO
                	//decide cuánto se mueve en esta vuelta.
                    clasificador.pesos[d] -= PASO * gradiente[d] / n;
                }
                clasificador.sesgo -= PASO * gradienteSesgo / n;
            }
            return clasificador;
        }

        //probabilidad(x) = sigmoide(pesos . x + sesgo) = 1 / (1 + e^(-(pesos . x + sesgo)))
        double probabilidad(float[] x) {
            double z = sesgo;
            for (int d = 0; d < x.length; d++) {
                z += pesos[d] * x[d];
            }
            return 1 / (1 + Math.exp(-z));
        }

        boolean detecta(float[] x) {
            return probabilidad(x) >= 0.5;
        }
    }
}
