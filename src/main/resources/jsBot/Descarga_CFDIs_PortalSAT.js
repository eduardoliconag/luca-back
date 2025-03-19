const puppeteer = require('puppeteer');
const path = require('path');
const fs = require('fs');
const args = process.argv.slice(2);

const paginaPrincipal = 'https://portalcfdi.facturaelectronica.sat.gob.mx/';

const rutaCert = args[0];
const rutaKey = args[1];
const passwordFiel = args[2];
const selectedYear = args[3];
const selectedMonth = args[4];
const diaInicio = parseInt(args[5]);
const diaFin = parseInt(args[6]);
const downloadPath = path.resolve(args[7]);

const resultados = {descargados: 0, lastDate: ""};

async function main() {
    const { browser, page } = await iniciarNavegador();

    try {
        await abrirPagina(page);
        await elementoClick(page, '#buttonFiel', 5000, 1000, '#privateKeyPassword');
        const rutaCertificado = path.resolve(rutaCert);
        await subirArchivo(page, '#fileCertificate', rutaCertificado);
        const rutaLlave = path.resolve(rutaKey);
        await subirArchivo(page, '#filePrivateKey', rutaLlave);
        await escribirEnElemento(page, '#privateKeyPassword', passwordFiel);
        await elementoClick(page, '#submit', 25000, 5000, '#ctl00_MainContent_UpnlBusqueda');
        await elementoClick(page, 'a[title="Facturas Recibidas"]', 5000);
        await elementoClick(page, '#ctl00_MainContent_RdoFechas', 5000);
        await seleccionarOpcion(page, '#DdlAnio', selectedYear, 1000);
        await seleccionarOpcion(page, '#ctl00_MainContent_CldFecha_DdlMes', selectedMonth, 1000);
        await elementoClick(page, '#ctl00_MainContent_BtnBusqueda', 10000);
        await seleccionarDia(page, '#ctl00_MainContent_CldFecha_DdlDia', diaInicio, diaFin);

    } catch (error) {
        console.error("❌ Error en la ejecución:", error);
    } finally {
        if (page.url().includes("ConsultaReceptor.aspx")) {
            await elementoClick(page, '#anchorClose', 10000, 2000);
        }

        console.log(JSON.stringify(resultados));
        console.log("--- Navegador cerrado ---");

        if (browser && browser.process() !== null) {
            await browser.close();
        }
    }
}

/**
 * Inicia una nueva instancia del navegador Puppeteer y configura su comportamiento de descarga.
 *
 * @returns {Promise<{browser: import('puppeteer').Browser, page: import('puppeteer').Page}>}
 *
 * Funcionalidad:
 * - Lanza un navegador con opciones para evitar problemas de permisos y extensiones.
 * - Crea una nueva pestaña con un tamaño de viewport predefinido.
 * - Configura el navegador para permitir descargas en la ruta especificada.
 * - Verifica si la carpeta de descargas existe; si no, la crea automáticamente.
 *
 * 📌 Nota: `headless: false` permite ver la interacción en tiempo real.
 */
async function iniciarNavegador() {
    // Lanza una nueva instancia del navegador Puppeteer con opciones personalizadas
    const browser = await puppeteer.launch({
        headless: false, // Modo visible para depuración (cambiar a true para ejecución en segundo plano)
        args: [
            `--disable-extensions`, // Desactiva todas las extensiones para evitar conflictos
            `--no-sandbox`, // Permite ejecutar Puppeteer sin restricciones de seguridad (necesario en algunos entornos)
            `--disable-setuid-sandbox` // Otra opción para evitar restricciones en entornos Linux
        ]
    });

    // Crea una nueva pestaña en el navegador
    const page = await browser.newPage();
    await page.setViewport({ width: 1080, height: 1024 }); // Define el tamaño de la ventana para evitar cambios inesperados en la UI

    // Crea una sesión del protocolo Chrome DevTools (CDP) para configurar opciones avanzadas
    const client = await page.target().createCDPSession();

    // Configura el comportamiento de descargas automáticas
    await client.send('Page.setDownloadBehavior', {
        behavior: 'allow', // Permite descargas automáticas sin mostrar diálogos
        downloadPath: downloadPath // Define la ruta donde se guardarán los archivos descargados
    });

    // Verifica si la carpeta de descargas existe; si no, la crea automáticamente
    if (!fs.existsSync(downloadPath)) {
        fs.mkdirSync(downloadPath, { recursive: true }); // Crea la carpeta y sus directorios padres si no existen
        console.log(`Carpeta creada: ${downloadPath}`);
    }

    // Retorna el navegador y la pestaña para su uso en otras funciones
    return { browser, page };
}

/**
 * Abre una página en Puppeteer y verifica que la URL cargada sea la esperada.
 * Si no coincide, reintenta hasta 3 veces antes de lanzar un error.
 *
 * @param {import('puppeteer').Page} page - Instancia de la página en Puppeteer.
 * @param {string} url - URL a la que se desea acceder.
 * @param {string} [waitUntil='networkidle2'] - Estrategia de espera antes de continuar (por defecto, 'networkidle2').
 * @param {number} [timeout=20000] - Tiempo máximo de espera en milisegundos (por defecto, 20 segundos).
 *
 * 📌 Estrategia 'networkidle2': Espera hasta que no haya más de 2 conexiones de red activas antes de continuar.
 */
async function abrirPagina(page, url = paginaPrincipal, waitUntil = 'networkidle2', timeout = 20000) {
    const intentosMax = 3; // Número máximo de intentos permitidos

    for (let intento = 1; intento <= intentosMax; intento++) {
        try {
            await page.goto(url, { waitUntil, timeout }); // Navega a la URL especificada

            const urlActual = page.url(); // Obtiene la URL actual después de la carga

            // Si la URL cargada es la esperada, se finaliza la función exitosamente
            if (urlActual === url || url === paginaPrincipal) {
                console.log(`✅ Se accedió correctamente a ${url} (Intento ${intento}/${intentosMax})`);
                return;
            }
        } catch (error) {
            console.error(`❌ Error al acceder a ${url} (Intento ${intento}/${intentosMax}).`);
        }

        // Si no se logró el acceso, intenta nuevamente (hasta el máximo permitido)
        if (intento < intentosMax) {
            await new Promise(r => setTimeout(r, 2000)); // Espera 2 segundos para mayor estabilidad
        } else {
            throw new Error(`No se pudo acceder a ${url} después de ${intentosMax} intentos.`);
        }
    }
}

/**
 * Verifica si un elemento existe en la página y hace clic en él.
 * Si se proporciona un `selectorAux`, se verifica su existencia después del clic
 * para determinar si la acción fue exitosa antes de esperar el tiempo adicional.
 *
 * @param {import('puppeteer').Page} page - Instancia de la página en Puppeteer.
 * @param {string} selector - Selector del elemento a buscar y hacer clic.
 * @param {number} [timeout=5000] - Tiempo máximo de espera en milisegundos antes de fallar si el elemento no aparece.
 * @param {number} [espera=1000] - Tiempo de espera en milisegundos después de la interacción si no se detecta `selectorAux`.
 * @param {string} [selectorAux=null] - Selector de un elemento auxiliar que, si aparece, indica que la acción fue exitosa y se omite la espera.
 *
 * @returns {Promise<boolean>} Devuelve `true` si la interacción fue exitosa, de lo contrario lanza un error.
 */
async function elementoClick(page, selector, timeout = 5000, espera = 1000, selectorAux = null) {
    try {
        // Espera a que el elemento esté disponible en la página
        const elemento = await page.waitForSelector(selector, { timeout });
        await elemento.click(); // Realiza la acción de clic
        console.log(`✅ Se interactuó con el elemento ${selector}.`);

        // Si hay un selector auxiliar, verificamos su aparición
        if (selectorAux) {
            try {
                await page.waitForSelector(selectorAux, { timeout }); // Espera a que aparezca el elemento auxiliar
                console.log(`✅ Se detectó ${selectorAux}, confirmando que la acción fue exitosa.`);
            } catch {
                // Si el selector auxiliar no aparece, se aplica la espera definida
                await new Promise(r => setTimeout(r, espera));
            }
        } else {
            // Si no hay selector auxiliar, espera un tiempo predeterminado (2s)
            await new Promise(r => setTimeout(r, 2000));
        }
        return true; // Indica que la interacción fue exitosa
    } catch (error) {
        throw new Error(`No se encontró el elemento ${selector} en ${timeout}ms.`);
    }
}

/**
 * Sube un archivo a un input de tipo file en Puppeteer.
 *
 * @param {import('puppeteer').Page} page - Página de Puppeteer.
 * @param {string} selector - Selector del input file.
 * @param {string} rutaArchivo - Ruta absoluta del archivo a subir.
 * @param {number} [timeout=5000] - Tiempo máximo de espera en milisegundos.
 */
async function subirArchivo(page, selector, rutaArchivo, timeout = 5000) {
    try {
        const inputFile = await page.waitForSelector(selector, { timeout });
        await inputFile.uploadFile(rutaArchivo);

        console.log(`✅ Archivo subido exitosamente: ${rutaArchivo}`);
        return true;
    } catch (error) {
        throw new Error(`Error al subir el archivo (${rutaArchivo}).`);
    }
}

/**
 * Verifica si un elemento existe en la página y escribe en él.
 *
 * @param {import('puppeteer').Page} page - Página de Puppeteer.
 * @param {string} selector - Selector del elemento a buscar.
 * @param {string} texto - Texto a ingresar en el campo.
 * @param {number} [timeout=5000] - Tiempo máximo de espera en milisegundos.
 * @param {number} [delayEscritura=100] - Tiempo entre cada pulsación de tecla en milisegundos.
 * @returns {boolean} - Retorna `true` si la escritura fue exitosa, `false` si falló.
 */
async function escribirEnElemento(page, selector, texto, timeout = 5000, delayEscritura = 100) {
    try {
        await page.waitForSelector(selector, { timeout });
        await page.type(selector, texto, { delay: delayEscritura });

        console.log(`✅ Se escribió correctamente en ${selector}.`);
        return true;
    } catch (error) {
        throw new Error(`No se pudo escribir en ${selector} dentro del tiempo límite (${timeout}ms).`);
    }
}

/**
 * Selecciona una opción en un elemento `<select>` y dispara un evento de cambio.
 *
 * @param {import('puppeteer').Page} page - Página de Puppeteer.
 * @param {string} selector - Selector del `<select>`.
 * @param {string} valor - Valor de la opción a seleccionar.
 * @param {number} [timeout=5000] - Tiempo máximo de espera en milisegundos antes de fallar si el `<select>` no aparece.
 * @param {number} [espera=3000] - Tiempo de espera después de seleccionar (para simular la reacción del sitio).
 *
 * @returns {Promise<boolean>} - `true` si la selección fue exitosa, lanza un error en caso de fallo.
 */
async function seleccionarOpcion(page, selector, valor, timeout = 5000, espera = 3000) {
    try {
        // Esperar a que el elemento `<select>` esté disponible en la página
        await page.waitForSelector(selector, { timeout });

        // Verificar si el valor existe dentro de las opciones del `<select>`
        const existeOpcion = await page.evaluate((selector, valor) => {
            const select = document.querySelector(selector);
            if (!select) return false; // Validación extra en caso de que no exista el selector
            return [...select.options].some(opt => opt.value === valor);
        }, selector, valor);

        if (!existeOpcion) {
            throw new Error(`El valor "${valor}" no está disponible en ${selector}.`);
        }

        // Seleccionar la opción dentro del `<select>`
        await page.select(selector, valor);
        console.log(`✅ Se seleccionó "${valor}" en ${selector}.`);

        // Disparar manualmente un evento de cambio para asegurar la actualización en la página
        await page.evaluate(selector => {
            const event = new Event('change', { bubbles: true });
            document.querySelector(selector).dispatchEvent(event);
        }, selector);

        // Espera un tiempo después de la selección para permitir que la UI reaccione
        await new Promise(r => setTimeout(r, espera));

        return true; // Indicar éxito
    } catch (error) {
        throw new Error(`Error al seleccionar en ${selector}.`);
    }
}

/**
 * Itera sobre un rango de días y los selecciona en un `<select>`, ejecutando búsquedas y descargas.
 *
 * @param {import('puppeteer').Page} page - Página de Puppeteer.
 * @param {string} selector - Selector del `<select>` para seleccionar el día.
 * @param {number} inicio - Día de inicio del rango.
 * @param {number} fin - Día final del rango.
 */
async function seleccionarDia(page, selector, inicio, fin) {
    for (let actual = inicio; actual <= fin; actual++) {
        let valor = String(actual).padStart(2, '0'); // Formatear el día a dos dígitos (01, 02, ..., 31)

        // Esperar antes de interactuar (para evitar detección o bloqueos)
        await new Promise(r => setTimeout(r, 1500));

        // Seleccionar el día en el `<select>`
        await seleccionarOpcion(page, selector, valor);

        // Hacer clic en el botón de búsqueda después de seleccionar el día
        await elementoClick(page, '#ctl00_MainContent_BtnBusqueda', 10000, 3000);

        // Buscar y descargar archivos correspondientes a ese día
        await buscarbotonesDeDescarga(page, actual);

        // Esperar un poco antes de verificar la paginación
        await new Promise(r => setTimeout(r, 2000));

        try {
            // Obtener todas las páginas disponibles en la paginación
            const paginas = await page.$$('li.pg-normal a');

            if (paginas.length > 0) {
                for (const pagina of paginas) {
                    // Hacer clic en cada página de resultados
                    await pagina.click();

                    // Esperar para evitar sobrecarga en la página
                    await new Promise(r => setTimeout(r, 1000));

                    // Buscar botones de descarga en la nueva página
                    await buscarbotonesDeDescarga(page, actual);

                    // Esperar antes de cambiar de página
                    await new Promise(r => setTimeout(r, 1000));
                }
            }

        } catch (error) {
            console.warn(`No se encontraron más páginas para el día ${valor}.`);
        }

        // Guardar la última fecha procesada en el objeto `resultados`
        resultados.lastDate = `${selectedYear}-${selectedMonth.padStart(2, '0')}-${valor}`;
    }
}

/**
 * Busca los botones de descarga de CFDIs en la página y los activa si están disponibles.
 *
 * @param {import('puppeteer').Page} page - Página de Puppeteer.
 * @param {string} dia - Día actual en formato "DD".
 * @returns {Promise<number>} - Número de CFDIs encontrados y procesados.
 */
async function buscarbotonesDeDescarga(page, dia) {
    // Obtener todas las filas principales de la tabla (excluyendo sub-filas anidadas)
    const filasPadre = await page.$$('tr:not(tr tr)');
    let botones = [];

    for (const fila of filasPadre) {
        // Obtener el atributo "style" de la fila para verificar si está oculta
        const style = await fila.evaluate(node => node.getAttribute('style') || '');

        // Si la fila no está oculta, buscar el botón de descarga
        if (!style.includes('display: none;')) {
            const boton = await fila.$('span#BtnDescarga');
            if (boton) botones.push(boton);
        }
    }

    // Si no se encontraron botones, registrar un mensaje de error
    if (botones.length > 0) {
        for (const boton of botones) {
            // Hacer clic en cada botón de descarga
            await boton.click();

            // Esperar a que se complete la descarga antes de continuar
            await esperarDescarga(downloadPath);

            // Pequeño retraso entre descargas para evitar saturación
            await new Promise(r => setTimeout(r, 1000));
        }
        console.log(` ✅ Se encontraron ${botones.length} CFDIs en la fecha: ${dia}/${selectedMonth.padStart(2, '0')}/${selectedYear}.`);
    }

    return botones.length;
}

/**
 * Función para esperar la descarga de un archivo en una carpeta específica.
 *
 * @param {string} downloadPath - Ruta de la carpeta donde se espera la descarga.
 * @returns {Promise<string>} - Promesa que se resuelve con el nombre del archivo descargado.
 *
 * Esta función usa `fs.watch` para monitorear cambios en el directorio `downloadPath`.
 * Cuando se detecta un evento de tipo 'rename' (creación/movimiento de archivo),
 * se asume que la descarga ha finalizado y se resuelve la promesa con el nombre del archivo.
 *
 * 📌 Nota: `watcher.close()` detiene la observación una vez que se detecta el archivo.
 */
function esperarDescarga(downloadPath) {
    return new Promise((resolve) => {
        const watcher = fs.watch(downloadPath, (eventType, filename) => {
            if (eventType === 'rename' && filename) {
                resultados.descargados++;
                watcher.close();
                resolve(filename);
            }
        });
    });
}

main();