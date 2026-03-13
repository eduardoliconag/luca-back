// encoding: utf-8
const puppeteer = require('puppeteer');
const path = require('path');
const fs = require('fs');
const args = process.argv.slice(2);

// Forzar UTF-8 en consola Windows para que los acentos se muestren correctamente
if (process.platform === 'win32') {
    try {
        const { execSync } = require('child_process');
        execSync('chcp 65001 >nul 2>&1', { stdio: 'ignore', windowsHide: true });
    } catch (_) { /* ignorar si falla */ }
}

const paginaPrincipal = 'https://portalcfdi.facturaelectronica.sat.gob.mx/';

const rutaCert = args[0];
const rutaKey = args[1];
const passwordFiel = args[2];
const selectedYear = args[3];
const selectedMonth = args[4];
const diaInicio = parseInt(args[5]);
const diaFin = parseInt(args[6]);
const downloadPath = path.resolve(args[7]);
const rfc = args[10]; 
const botId = args[8];
const todoElMes = args[9] === "true";

const resultados = {descargados: 0, isForDay: 1, diaOrPag: 0, totalPag: 0};
const limiteDePaginas = 20;


/** Devuelve el número de días del mes (1-12); considera año bisiesto en febrero. */
function diasEnMes(anio, mes) {
    const m = Number(mes);
    if (m === 2) {
        const esBisiesto = (anio % 4 === 0 && anio % 100 !== 0) || anio % 400 === 0;
        return esBisiesto ? 29 : 28;
    }
    if ([4, 6, 9, 11].includes(m)) return 30;
    return 31;
}

async function main() {
    const { browser, page } = await iniciarNavegador();

    try {
        await abrirPagina(page);
        await elementoClick(page, '#buttonFiel', 5000, 3000, '#privateKeyPassword');
        const rutaCertificado = path.resolve(rutaCert);
        await subirArchivoConBoton(page, '#btnCertificate', '#fileCertificate', rutaCertificado);
        const rutaLlave = path.resolve(rutaKey);
        await subirArchivoConBoton(page, '#btnPrivateKey', '#filePrivateKey', rutaLlave);
        await comprobarRFC(page, '#rfc', 3000);
        await escribirEnElemento(page, '#privateKeyPassword', passwordFiel);
        await enviarFormularioEfirma(page);
        await esperarPaginaEstable(page, 3000);
        await verificarErroresInternos(page);
        await verificarCredenciales(page);
        await verificarBloqueoSesionAntesDeClick(page);
        await elementoClick(page, 'a[title="Facturas Recibidas"]', 5000);
        await elementoClick(page, '#ctl00_MainContent_RdoFechas', 5000);
        await seleccionarOpcion(page, '#DdlAnio', selectedYear, 2000, 2000);
        await page.waitForFunction(() => {
                const select = document.querySelector('#ctl00_MainContent_CldFecha_DdlMes');
                return select && select.options.length > 1;
        }, { timeout: 10000 });

    await seleccionarOpcion(page, '#ctl00_MainContent_CldFecha_DdlMes', selectedMonth, 2000, 2000);
        const selectorDia = '#ctl00_MainContent_CldFecha_DdlDia';
        const anioNum = parseInt(selectedYear, 10) || new Date().getFullYear();
        const mesNum = parseInt(selectedMonth, 10) || 1;
        const maxDia = diasEnMes(anioNum, mesNum);
        const diaInicioNum = Math.max(1, Math.min(parseInt(diaInicio, 10) || 1, maxDia));
        const diaFinNum = Math.max(diaInicioNum, Math.min(parseInt(diaFin, 10) || 31, maxDia));
        for (let intento = 0; intento < 3; intento++) {
            await page.waitForSelector(selectorDia, { timeout: 5000 }).catch(() => null);
            await new Promise(r => setTimeout(r, 600 + intento * 500));
            const listo = await page.evaluate(sel => {
                const select = document.querySelector(sel);
                if (!select) return false;
                const opts = [...select.options].filter(o => o.value && o.value.length > 0);
                return opts.length > 0;
            }, selectorDia);
            if (listo) break;
            await page.evaluate(selector => {
                const el = document.querySelector(selector);
                if (el) el.dispatchEvent(new Event('change', { bubbles: true }));
            }, '#ctl00_MainContent_CldFecha_DdlMes');
            await new Promise(r => setTimeout(r, 1000));
        }
        await new Promise(r => setTimeout(r, 500));
        await seleccionarOpcion(page, selectorDia, String(diaInicioNum).padStart(2, '0'), 5000, 1500);
        await clicBuscarCFDI(page);
        await seleccionarDia(page, selectorDia, diaInicioNum, diaFinNum);
    } catch (error) {
        console.error(error);
        console.log(JSON.stringify(resultados));
    } finally {
        if (page.url().includes("ConsultaReceptor.aspx")) {
            await elementoClick(page, '#anchorClose', 5000, 500);
        }
        // console.log(JSON.stringify(resultados));
        // console.log(`(${botId}) --- Navegador cerrado ---`);
        await browser.close();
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
    const headless = process.env.PUPPETEER_HEADLESS === 'false' || process.platform !== 'win32';
    const launchOpts = {
        headless,
        args: [
            '--disable-extensions',
            '--no-sandbox',
            '--disable-setuid-sandbox',
            '--disable-dev-shm-usage',
            '--disable-gpu'
        ]
    };
    if (process.env.PUPPETEER_EXECUTABLE_PATH) {
        launchOpts.executablePath = process.env.PUPPETEER_EXECUTABLE_PATH;
    }
    const browser = await puppeteer.launch(launchOpts);

    // Crea una nueva pestaña en el navegador
    const page = await browser.newPage();
    await page.setUserAgent('Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36');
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
        // console.log(`(${botId}) Carpeta creada: ${downloadPath}`);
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
async function abrirPagina(page, url = paginaPrincipal, waitUntil = 'networkidle2', timeout = 10000) {
    const intentosMax = 3; // Número máximo de intentos permitidos

    for (let intento = 1; intento <= intentosMax; intento++) {
        try {
            await page.goto(url, { waitUntil, timeout }); // Navega a la URL especificada

            const urlActual = page.url(); // Obtiene la URL actual después de la carga

            // Si la URL cargada es la esperada, se finaliza la función exitosamente
            if (urlActual === url || url === paginaPrincipal) {
                // console.log(`(${botId}) ✅ Se accedió correctamente a ${url} (Intento ${intento}/${intentosMax})`);
                return;
            }
        } catch (error) {
            // console.error(`(${botId}) ❌ Error al acceder a ${url} (Intento ${intento}/${intentosMax}).`);
        }

        // Si no se logró el acceso, intenta nuevamente (hasta el máximo permitido)
        if (intento === intentosMax) {
            //throw new Error(`No se pudo acceder a ${url} después de ${intentosMax} intentos.`);
            //console.error(`No se pudo acceder a ${url} después de ${intentosMax} intentos.`);
            console.error("No se pudo acceder a la p\u00E1gina.");
            process.exit();
        }
    }
}

/**
 * Verifica si un elemento existe en la página y hace clic en él.
 * Si se proporciona `selectorAux`, se espera su aparición tras el clic para validar éxito.
 * Si se proporciona `selectorError`, se captura su mensaje y lanza un error si aparece.
 *
 * @param {import('puppeteer').Page} page - Instancia de la página en Puppeteer.
 * @param {string} selector - Selector del elemento a hacer clic.
 * @param {number} [timeout=5000] - Tiempo máximo de espera en milisegundos.
 * @param {number} [espera=1000] - Tiempo de espera adicional después del clic.
 * @param {string} [selectorAux=null] - Selector de un elemento que indica éxito.
 * @param {string} [selectorError=null] - Selector del mensaje de error.
 *
 * @returns {Promise<boolean>} Devuelve `true` si la interacción fue exitosa, o lanza un error con el mensaje del `selectorError`.
 */
async function elementoClick(page, selector, timeout = 5000, espera = 1000, selectorAux = null, selectorError = null) {
    try {
        // Espera a que el elemento esté disponible en la página
        const elemento = await page.waitForSelector(selector, { timeout });
        //await verificarBloqueoSesionAntesDeClick (page);
        await elemento.click(); // Realiza la acción de clic
        // console.log(`(${botId}) ✅ Se interactuó con el elemento ${selector}.`);

        // Si hay un selector de error, verificamos si aparece
        if (selectorError) {
            const visible = await page.evaluate(selector => {
                const elemento = document.querySelector(selector);
                return elemento && window.getComputedStyle(elemento).display !== 'none' && elemento.innerText.trim() !== '';
            }, selectorError);

            if (visible) {
                const mensajeError = await page.$eval(selectorError, el => el.innerText.trim());
                //throw new Error(`login${mensajeError}`);
            }
        }

        // Si hay un selector auxiliar, verificamos su aparición
        if (selectorAux) {
            try {
                await page.waitForSelector(selectorAux, { timeout }); // Espera a que aparezca el elemento auxiliar
               //  console.log(`(${botId}) ✅ Se detectó ${selectorAux}, confirmando que la acción fue exitosa.`);
            } catch {
                //throw new Error(`No se encontró el elemento ${selectorAux}, confirmando que la acción no fue exitosa.`);
            }
        } else {
            // Si no hay selector auxiliar, espera un tiempo predeterminado (2s)
            await new Promise(r => setTimeout(r, espera));
        }
        return true; // Indica que la interacción fue exitosa
    } catch (error) {
       // throw new Error(`${error.message}`);
    }
}

/**
 * Clic robusto en el botón "Buscar CFDI". La página del SAT es sensible: se hace scroll al elemento,
 * se espera a que esté habilitado, se disparan eventos y se usa reintento por si el primer clic no responde.
 *
 * @param {import('puppeteer').Page} page - Instancia de la página.
 * @param {number} [reintentos=3] - Número de intentos de clic.
 */
async function clicBuscarCFDI(page, reintentos = 3) {
    const selector = '#ctl00_MainContent_BtnBusqueda';
    for (let i = 0; i < reintentos; i++) {
        try {
            await page.waitForSelector(selector, { timeout: 8000 });
            await page.evaluate(selector => {
                const btn = document.querySelector(selector);
                if (btn) {
                    btn.scrollIntoView({ behavior: 'instant', block: 'center' });
                }
            }, selector);
            await new Promise(r => setTimeout(r, 400));
            const estaHabilitado = await page.evaluate(selector => {
                const btn = document.querySelector(selector);
                return btn && !btn.disabled && window.getComputedStyle(btn).visibility !== 'hidden';
            }, selector);
            if (!estaHabilitado) {
                await new Promise(r => setTimeout(r, 800));
            }
            await page.evaluate(selector => {
                const btn = document.querySelector(selector);
                if (btn) {
                    btn.focus();
                    btn.dispatchEvent(new MouseEvent('click', { bubbles: true, cancelable: true, view: window }));
                }
            }, selector);
            await new Promise(r => setTimeout(r, 2000));
            const tablaOResultado = await page.$('#ctl00_MainContent_UpnlBusqueda table, #ctl00_MainContent_UpdatePanel1, .GridStyle, [id*="GridView"]');
            if (tablaOResultado) return;
            await new Promise(r => setTimeout(r, 2500));
        } catch (e) {
            if (i === reintentos - 1) {
                console.error("$$$ No se pudo ejecutar la b\u00FAsqueda CFDI. Compruebe que A\u00F1o, Mes y D\u00EDa est\u00E9n seleccionados.");
                throw e;
            }
            await new Promise(r => setTimeout(r, 1200));
        }
    }
}

/**
 * Envía el formulario de e.firma (Enviar) con pausa previa y espera de navegación
 * para reducir errores 500 del servidor del SAT.
 */
async function enviarFormularioEfirma(page) {
    const selectorBoton = '#submit';
    await page.waitForSelector(selectorBoton, { timeout: 8000 });
    await new Promise(r => setTimeout(r, 4000));
    const navPromise = page.waitForNavigation({ waitUntil: 'domcontentloaded', timeout: 25000 }).catch(() => null);
    await page.evaluate(sel => {
        const btn = document.querySelector(sel);
        if (btn) {
            btn.scrollIntoView({ behavior: 'instant', block: 'center' });
            btn.focus();
            btn.click();
        }
    }, selectorBoton);
    await navPromise;
    try {
        await page.waitForSelector('#ctl00_MainContent_UpnlBusqueda', { timeout: 15000 });
    } catch (_) {
        const bodyText = await evaluateConReintento(page, () => document.body ? document.body.innerText : '').catch(() => '');
        if (esPaginaErrorServidor(bodyText)) {
            console.error("El portal del SAT respondi\u00F3 con un error del servidor (Runtime Error / 500). Es un fallo del lado del SAT. Intente de nuevo en unos minutos o m\u00E1s tarde.");
            process.exit();
        }
    }
}

/**
 * Verifica si existe un mensaje de bloqueo por exceso de sesiones.
 * Si lo detecta, lanza una excepción antes de continuar con el flujo.
 *
 * @param {import('puppeteer').Page} page - Instancia de la página.
 * @throws {Error} Si se encuentra el mensaje de bloqueo del SAT.
 */
async function verificarBloqueoSesionAntesDeClick(page) {
    const mensajeBloqueo = await evaluateConReintento(page, () => {
        const posiblesMensajes = Array.from(document.querySelectorAll('div, span, p'))
            .map(el => el.innerText.trim())
            .filter(texto => texto.includes('Se ha alcanzado la cantidad m\u00E1xima de sesiones permitidas'));
        return posiblesMensajes.length > 0 ? posiblesMensajes[0] : null;
    });

    if (mensajeBloqueo) {
        //throw new Error(`Cantidad se sesiones permitidas excedida`);
        console.error("Se ha excedido el n\u00FAmero de sesiones permitidas. Cierre otra sesi\u00F3n para continuar.");
        process.exit();

    }
}

/**
 * Espera a que la página esté estable tras una navegación (evita "Execution context was destroyed").
 */
async function esperarPaginaEstable(page, ms = 3000) {
    try {
        await page.waitForFunction(() => document.readyState === 'complete', { timeout: 10000 });
    } catch (_) { /* ignorar */ }
    await new Promise(r => setTimeout(r, ms));
}

/**
 * Ejecuta page.evaluate con reintentos si el contexto se destruye por una navegación.
 */
async function evaluateConReintento(page, pageFunction, maxReintentos = 3) {
    for (let i = 0; i < maxReintentos; i++) {
        try {
            return await page.evaluate(pageFunction);
        } catch (e) {
            const msg = e && e.message ? e.message : '';
            if (i === maxReintentos - 1 || !msg.includes('Execution context was destroyed')) throw e;
            await new Promise(r => setTimeout(r, 2000));
        }
    }
}

/**
 * Verifica si existe un mensaje generado por un error interno.
 * Si lo detecta, lanza una excepción antes de continuar con el flujo.
 *
 * @param {import('puppeteer').Page} page - Instancia de la página.
 * @throws {Error} Si se encuentra el mensaje de error por parte del SAT.
 */
function esPaginaErrorServidor(bodyText) {
    if (!bodyText) return false;
    const t = bodyText.toLowerCase();
    return t.includes('server error in') ||
           t.includes("runtime error") ||
           t.includes('error: http 500') ||
           t.includes('error 500') ||
           t.includes("an exception occurred while processing your request");
}

async function verificarErroresInternos(page) {
    await new Promise(resolve => setTimeout(resolve, 1500));
    const bodyText = await evaluateConReintento(page, () => document.body ? document.body.innerText : '').catch(() => '');
    if (esPaginaErrorServidor(bodyText)) {
        console.error("El portal del SAT respondi\u00F3 con un error del servidor (Runtime Error / 500). Es un fallo del lado del SAT. Intente de nuevo en unos minutos o m\u00E1s tarde.");
        process.exit();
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

       //  console.log(`(${botId}) ✅ Archivo subido exitosamente: ${rutaArchivo}`);
        return true;
    } catch (error) {
        //throw new Error(`Error al subir el archivo (${rutaArchivo}).`);
        console.error("Error al cargar los archivos .cer y .key. Int\u00E9ntelo nuevamente.");
        process.exit();
    }
}

/**
 * Sube el archivo al input type=file SIN hacer clic en "Buscar", para que no se abra
 * el explorador de archivos del sistema (que se queda abierto y bloquea las descargas).
 * Se inyecta el archivo y se disparan change/input para que el portal procese el .cer/.key.
 *
 * @param {import('puppeteer').Page} page - Página de Puppeteer.
 * @param {string} selectorBoton - No se usa (se mantiene por compatibilidad de firma).
 * @param {string} selectorInput - Selector del input type=file (#fileCertificate, #filePrivateKey).
 * @param {string} rutaArchivo - Ruta absoluta del archivo a subir.
 * @param {number} [timeout=5000] - Tiempo máximo de espera en milisegundos.
 */
async function subirArchivoConBoton(page, selectorBoton, selectorInput, rutaArchivo, timeout = 5000) {
    try {
        const inputFile = await page.waitForSelector(selectorInput, { timeout });
        await inputFile.uploadFile(rutaArchivo);
        await page.evaluate(selector => {
            const input = document.querySelector(selector);
            if (input) {
                input.dispatchEvent(new Event('change', { bubbles: true }));
                input.dispatchEvent(new Event('input', { bubbles: true }));
            }
        }, selectorInput);
        await new Promise(r => setTimeout(r, 800));
        return true;
    } catch (error) {
        console.error("Error al cargar los archivos .cer y .key. Int\u00E9ntelo nuevamente.");
        process.exit();
    }
}

/**
 * Verifica si un elemento existe en la página y escribe en él con un tiempo total fijo.
 *
 * @param {import('puppeteer').Page} page - Página de Puppeteer.
 * @param {string} selector - Selector del elemento a buscar.
 * @param {string} texto - Texto a ingresar en el campo.
 * @param {number} [timeout=5000] - Tiempo máximo de espera en milisegundos.
 * @param {number} [tiempoTotal=1000] - Tiempo total para escribir el texto en milisegundos.
 * @returns {boolean} - Retorna `true` si la escritura fue exitosa, `false` si falló.
 */
async function escribirEnElemento(page, selector, texto, timeout = 5000, tiempoTotal = 1500) {
    try {
        await page.waitForSelector(selector, { timeout });

        // Calcular el tiempo entre cada tecla
        const longitudTexto = texto.length;
        const delayEscritura = longitudTexto > 0 ? tiempoTotal / longitudTexto : 0;

        // Borrar y escribir el texto con el tiempo calculado
        await page.focus(selector);
        await page.evaluate(selector => document.querySelector(selector).value = '', selector); // Limpiar campo
        await page.type(selector, texto, { delay: delayEscritura });

        // console.log(`(${botId}) ✅ Se escribió correctamente en ${selector}.`);
        return true;
    } catch (error) {
        //throw new Error(`No se pudo escribir en ${selector} dentro del tiempo límite (${timeout}ms).`);
        console.error("$$$ No se pudo escribir en " + selector + " dentro del tiempo l\u00EDmite (" + timeout + "ms).");
        process.exit();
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
        await page.evaluate(selector => {
            const element = document.querySelector(selector);
            if (element) {
                element.scrollIntoView({ behavior: "smooth", block: "center" });
            }
        }, selector);

        // El SAT a veces usa "1","2"... y en config usamos "01","02"... Normalizar: probar con y sin cero a la izquierda.
        const valorSinCero = /^\d+$/.test(valor) ? String(parseInt(valor, 10)) : valor;
        const valorConCero = /^\d+$/.test(valor) && valor.length <= 2 ? valor.padStart(2, '0') : valor;
        const valoresAProbar = [valor, valorSinCero, valorConCero].filter((v, i, a) => a.indexOf(v) === i);

        const valorEnPagina = await page.evaluate((selector, valores) => {
            const select = document.querySelector(selector);
            if (!select) return null;
            const opts = [...select.options];
            for (const v of valores) {
                if (opts.some(opt => opt.value === v)) return v;
            }
            return null;
        }, selector, valoresAProbar);

        if (valorEnPagina === null) {
            console.error("$$$ El valor " + valor + " no est\u00E1 disponible en " + selector + ". Valores del dropdown: use 1-12 para mes, 1-31 para d\u00EDa (con o sin cero).");
            process.exit();
        }

        // Seleccionar la opción dentro del `<select>` con el valor que sí tiene la página
        await page.select(selector, valorEnPagina);
        // console.log(`(${botId}) ✅ Se seleccionó "${valor}" en ${selector}.`);

        // Disparar manualmente un evento de cambio para asegurar la actualización en la página
        await page.evaluate(selector => {
            const event = new Event('change', { bubbles: true });
            document.querySelector(selector).dispatchEvent(event);
        }, selector);

        // Espera un tiempo después de la selección para permitir que la UI reaccione
        await new Promise(r => setTimeout(r, espera));

        return true; // Indicar éxito
    } catch (error) {
        //throw new Error(`Error al seleccionar en ${selector}.`);
        console.error(`$$$ Error al seleccionar en ${selector}.`);
        process.exit();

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
    try {
        let paginas = await page.$$('li.pg-normal a');
        let numPaginas = paginas.length;

        /*if(todoElMes){
            if (numPaginas > limiteDePaginas) {
                resultados.isForDay = 1;
                await seleccionarDiasConPaginacion(page, selector, inicio, fin);
            } else {
                resultados.isForDay = 0;
                await seleccionarDiasSinPaginacion(page);
            }
        } else {
            resultados.isForDay = 1;
            await seleccionarDiasConPaginacion(page, selector, inicio, fin);
        }*/
        resultados.isForDay = 1;
            await seleccionarDiasConPaginacion(page, selector, inicio, fin);
    } catch (error) {
        if (error.message.includes("Se ha alcanzado el limite de 2,000 descargas por d\u00EDa")) {
            console.error(error)
            process.exit();
            //throw error;
        }
        //throw new Error(`Error al seleccionar ${selector} :`+ error);
        console.error(`$$$ Error al seleccionar ${selector} :`+ error);
        process.exit();
    }
}

/**
 * Maneja la selección de días cuando hay más de 20 páginas de resultados.
 */
async function seleccionarDiasConPaginacion(page, selector, inicio, fin) {
    for (let actual = inicio; actual <= fin; actual++) {
        let valor = String(actual).padStart(2, '0');

        await seleccionarOpcion(page, selector, valor);
        await clicBuscarCFDI(page);
        resultados.diaOrPag = actual;
        await buscarbotonesDeDescarga(page, `fecha: ${actual}/${selectedMonth.padStart(2, '0')}/${selectedYear}`);
        console.log(JSON.stringify(resultados));

        let paginas = await page.$$('li.pg-normal a');
        for (const pagina of paginas) {
            await pagina.click();
            await new Promise(r => setTimeout(r, 1000));
            await buscarbotonesDeDescarga(page, `fecha: ${actual}/${selectedMonth.padStart(2, '0')}/${selectedYear}`);
            console.log(JSON.stringify(resultados));
        }
    }
}

/**
 * Verifica si se ha alcanzado el límite de 2,000 descargas diarias impuesto por el SAT.
 *
 * @param {import('puppeteer').Page} page - Instancia actual de la página.
 * @throws {Error} Si el mensaje de límite de descarga es visible.
 */
async function verificarLimiteDescargasSAT(page) {
    //await new Promise(resolve => setTimeout(resolve, 1000));
    const mensajeLimite = await page.evaluate(() => {
        const elementos = Array.from(document.querySelectorAll('div, span, p'));
        return elementos.map(el => el.innerText.trim())
            .find(texto =>
                texto.includes('Ya no puedes descargar m\u00E1s documentos') ||
                texto.includes('\u00FAnicamente se permite descargar un m\u00E1ximo de 2,000')
            );
    });

    if (mensajeLimite) {
        //throw new Error(`Se ha alcanzado el limite de 2,000 descargas por día`);
        console.error("Se ha alcanzado el limite de 2,000 descargas por d\u00EDa.");
        process.exit();
    }
}

async function verificarCredenciales(page) {
    const mensajeLimite = await evaluateConReintento(page, () => {
        const elementos = Array.from(document.querySelectorAll('div, span, p'));
        return elementos.map(el => el.innerText.trim())
            .find(texto =>
                texto.includes('Certificado, clave privada o contrase\u00F1a de clave privada inv\u00E1lidos, int\u00E9ntelo nuevamente.')
            );
    });

    if (mensajeLimite) {
        console.error("Certificado, clave privada o contrase\u00F1a de clave privada inv\u00E1lidos. Int\u00E9ntelo nuevamente.");
        process.exit();
    }
}

/**
 * Maneja la selección de días cuando hay 20 páginas o menos.
 */
async function seleccionarDiasSinPaginacion(page) {
    let paginas = await page.$$('li.pg-normal a');
    let numPaginas = paginas.length;
    resultados.totalPag = numPaginas;
    await buscarbotonesDeDescarga(page, `Página 1 de ${numPaginas + 1}`);
    console.log(JSON.stringify(resultados));

    for (let actual = 0; actual < numPaginas; actual++) {
        paginas = await page.$$('li.pg-normal a');
        if (paginas[actual]) {
            resultados.diaOrPag++;
            await paginas[actual].click();
            await new Promise(r => setTimeout(r, 100));
            if(actual == 5){
                console.log("homlam");
            }
            await buscarbotonesDeDescarga(page, `Página ${actual + 2} de ${numPaginas + 1}`);
            console.log(`${JSON.stringify(resultados)}`);
        }
    }
}


/**
 * Busca los botones de descarga de CFDIs en la página y los activa si están disponibles.
 *
 * @param {import('puppeteer').Page} page - Página de Puppeteer.
 * @param {string} cadena - Texto que identifica donde se encontraron los CFDIs;
 * @returns {Promise<number>} - Número de CFDIs encontrados y procesados.
 */
async function buscarbotonesDeDescarga(page, cadena) {
    // Obtener todas las filas principales de la tabla (excluyendo sub-filas anidadas)
    const filasPadre = await page.$$('tr:not(tr tr)');
    let botones = [];

    for (const fila of filasPadre) {
        // Obtener el atributo "style" de la fila para verificar si está oculta
        const style = await fila.evaluate(node => node.getAttribute('style') || '');

        // Si la fila no está oculta, buscar el botón de descarga
        if (!style.includes('display: none;')) {

            const textos = await fila.$$eval('td', tds => tds.map(td => td.innerText.trim()));

			// Si NO contiene "Nómina" ni "Traslado", agregar el botón
			const contienePalabraProhibida = textos.some(texto =>
				texto.includes('N\u00F3mina') || texto.includes('Traslado')
			);

            if (!contienePalabraProhibida) {
				const boton = await fila.$('span#BtnDescarga');
				if (boton) botones.push(boton);
			}
        }
    }

    // Si no se encontraron botones, registrar un mensaje de error
    if (botones.length > 0) {
        
        for (const boton of botones) {
            try {
                await verificarLimiteDescargasSAT(page);
                await page.evaluate(el => el.click(), boton);
                await new Promise(r => setTimeout(r, 600));
                await esperarDescarga(downloadPath);
                await new Promise(r => setTimeout(r, 400));
            } catch (error) {
                const msg = error && error.message ? error.message : String(error);
                if (!msg.includes('Tiempo de espera agotado')) {
                    console.error('$$$ Error inesperado:', msg);
                }
            }
        }
        // console.log(`(${botId})  ✅ Se encontraron ${botones.length} CFDIs en la ${cadena}.`);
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
/*function esperarDescarga(downloadPath) {
    return new Promise((resolve) => {
        const watcher = fs.watch(downloadPath, (eventType, filename) => {
            if (eventType === 'rename' && filename) {
                resultados.descargados++;
                watcher.close();
                resolve(filename);
            }
        });
    });
}*/
/**
 * Espera a que aparezca un archivo nuevo en downloadPath (no .crdownload).
 * Solo cuenta archivos que no existían al iniciar, para no confundir con descargas anteriores.
 */
function esperarDescarga(downloadPath, timeout = 25000) {
    const archivosIniciales = new Set();
    try {
        if (fs.existsSync(downloadPath)) {
            fs.readdirSync(downloadPath).forEach(name => archivosIniciales.add(name));
        }
    } catch (_) { /* carpeta no existe aún */ }

    const inicio = Date.now();
    return new Promise((resolve, reject) => {
        const interval = setInterval(() => {
            try {
                const archivos = fs.existsSync(downloadPath) ? fs.readdirSync(downloadPath) : [];
                const nuevoCompleto = archivos.find(name =>
                    !name.endsWith('.crdownload') && !archivosIniciales.has(name)
                );
                if (nuevoCompleto) {
                    clearInterval(interval);
                    archivosIniciales.add(nuevoCompleto);
                    resultados.descargados++;
                    return resolve(nuevoCompleto);
                }
            } catch (_) { /* ignorar error de lectura */ }

            if (Date.now() - inicio > timeout) {
                clearInterval(interval);
                console.error("$$$ Tiempo de espera agotado para descarga");
                reject(new Error("Tiempo de espera agotado para descarga"));
            }
        }, 400);
    });
}


async function comprobarRFC(page, selector, timeout = 5000) {
    try {
        // Espera a que el elemento esté disponible en la página
        const elemento = await page.waitForSelector(selector, { timeout });
		
		const rfcOnPage = await page.$eval(selector, el => el.value.trim());
		
		if(rfc !== rfcOnPage){
			resultados.error = "Las credenciales no corresponden al RFC registrado. Verifique e int\u00E9ntelo nuevamente.";
			/*console.log(`${JSON.stringify(resultados)}`);
			throw new Error(`${resultados.error}`);*/
            console.error(`${resultados.error}`);
            process.exit();
		} 
		
    } catch (error) {
		resultados.error = error.message;
		//console.log(`${JSON.stringify(resultados)}`);
        //throw new Error(`${error.message}`);
        console.error(`${resultados.error}`)
        process.exit();
    }
}

main();