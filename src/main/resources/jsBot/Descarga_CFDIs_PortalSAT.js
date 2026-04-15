const puppeteer = require('puppeteer');
const path = require('path');
const fs = require('fs');

const paginaPrincipal = 'https://portalcfdi.facturaelectronica.sat.gob.mx/';
const args = process.argv.slice(2);

const rutaCert = args[0];
const rutaKey = args[1];
const passwordFiel = args[2];
const selectedYear = args[3];
const selectedMonth = args[4];
const diaInicio = parseInt(args[5], 10);
const diaFin = parseInt(args[6], 10);
const downloadPath = path.resolve(args[7]);
const botId = args[8];
const todoElMes = args[9] === 'true';
const rfc = args[10];

const resultados = {
  descargados: 0,
  isForDay: 1,
  diaOrPag: 0,
  totalPag: 0,
  error: ''
};

const limiteDePaginas = 20;

function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

function fail(code, detail = '') {
  const err = new Error(code);
  err.code = code;
  err.detail = detail;
  throw err;
}

function isDetachedLikeError(error) {
  const msg = String(error?.message || '').toLowerCase();
  return (
    msg.includes('detached') ||
    msg.includes('node is detached') ||
    msg.includes('execution context was destroyed') ||
    msg.includes('cannot find context with specified id')
  );
}

function isProtocolTimeoutError(error) {
	const msg = String(error?.message || '').toLowerCase();
	return (
	  msg.includes('runtime.callfunctionon timed out') ||
	  msg.includes('protocolltimeout') ||
	  msg.includes('protocol timeout')
	);
  }

function setResultadoError(error) {
	const rawMessage = String(error?.message || '').trim();
	const rawDetail = String(error?.detail || '').trim();
  
	if (isDetachedLikeError(error) || isProtocolTimeoutError(error)) {
	  resultados.error = 'E-In';
	  resultados.detail =
		rawDetail ||
		rawMessage ||
		'La página tardó demasiado en responder durante una operación del navegador.';
	  return;
	}
  
	resultados.error = error?.code || rawMessage || 'E-In';
  
	if (rawDetail) {
	  resultados.detail = rawDetail;
	} else if (!error?.code && rawMessage) {
	  resultados.detail = rawMessage;
	}
  }

function logResultado() {
  console.log(JSON.stringify(resultados));
}

async function safeCloseBrowser(browser) {
  if (!browser) return;
  try {
    await browser.close();
  } catch (_) {}
}

async function retry(action, retries = 2, waitMs = 400) {
  let lastError;
  for (let i = 0; i <= retries; i++) {
    try {
      return await action();
    } catch (error) {
      lastError = error;
      if (i === retries) break;
      await sleep(waitMs);
    }
  }
  throw lastError;
}

(async () => {
  let browser;
  let page;

  try {
    ({ browser, page } = await iniciarNavegador());

    await abrirPagina(page);

    await elementoClick(page, '#buttonFiel', {
      timeout: 10000,
      waitForSelector: '#privateKeyPassword'
    });

    await subirArchivo(page, '#fileCertificate', path.resolve(rutaCert));
    await subirArchivo(page, '#filePrivateKey', path.resolve(rutaKey));
    await comprobarRFC(page, '#rfc', rfc);
    await escribirEnElemento(page, '#privateKeyPassword', passwordFiel);
    await enviarLoginSAT(page);

    await elementoClick(page, 'a[title="Facturas Recibidas"]', {
      timeout: 10000
    });

    await elementoClick(page, '#ctl00_MainContent_RdoFechas', {
      timeout: 10000
    });

    await seleccionarOpcion(page, '#DdlAnio', selectedYear, {
      timeout: 10000,
      label: 'Año',
      waitAfter: 1200
    });

    await seleccionarOpcion(page, '#ctl00_MainContent_CldFecha_DdlMes', selectedMonth, {
      timeout: 10000,
      label: 'Mes',
      waitAfter: 1200
    });

    await elementoClick(page, '#ctl00_MainContent_BtnBusqueda', {
      timeout: 10000,
      waitAfter: 1800
    });

    await seleccionarDia(page, '#ctl00_MainContent_CldFecha_DdlDia', diaInicio, diaFin);
  } catch (error) {
    setResultadoError(error);
    logResultado();
  } finally {
    if (page) {
      try {
        if (page.url().includes('ConsultaReceptor.aspx')) {
          const closeExists = await existeSelector(page, '#anchorClose', 1500);
          if (closeExists) {
            await elementoClick(page, '#anchorClose', {
              timeout: 5000,
              waitAfter: 500,
              failSilently: true
            });
          }
        }
      } catch (_) {}
    }

    await safeCloseBrowser(browser);
  }
})();

async function iniciarNavegador() {
  if (!fs.existsSync(downloadPath)) {
    fs.mkdirSync(downloadPath, { recursive: true });
  }

  const browser = await puppeteer.launch({
    headless: true,
	protocolTimeout: 120000,
    args: [
      '--disable-extensions',
      '--no-sandbox',
      '--disable-setuid-sandbox'
    ]
  });

  const page = await browser.newPage();
  await page.setViewport({ width: 1280, height: 1024 });
  await page.setDefaultTimeout(15000);

  const client = await page.target().createCDPSession();
  await client.send('Page.setDownloadBehavior', {
    behavior: 'allow',
    downloadPath
  });

  return { browser, page };
}

async function existeSelector(page, selector, timeout = 2000) {
  try {
    await page.waitForSelector(selector, { timeout });
    return true;
  } catch (_) {
    return false;
  }
}

async function abrirPagina(page, url = paginaPrincipal, waitUntil = 'networkidle2', timeout = 20000) {
  const intentosMax = 3;
  let ultimoError = null;

  for (let intento = 1; intento <= intentosMax; intento++) {
    try {
      await page.goto(url, { waitUntil, timeout });

      const urlActual = page.url();
      if (urlActual && (urlActual === url || url === paginaPrincipal)) {
        return true;
      }
    } catch (error) {
      ultimoError = error;
    }

    if (intento < intentosMax) {
      await sleep(1500);
    }
  }

  fail('E-NoAcceso', ultimoError?.message || `No se pudo acceder a ${url}`);
}

async function scrollIntoView(page, selector) {
  try {
    await page.evaluate(sel => {
      const el = document.querySelector(sel);
      if (el) {
        el.scrollIntoView({ behavior: 'auto', block: 'center' });
      }
    }, selector);
  } catch (error) {
    if (isDetachedLikeError(error)) {
      return;
    }
    throw error;
  }
}

async function elementoClick(page, selector, options = {}) {
  const {
    timeout = 5000,
    waitAfter = 1000,
    waitForSelector = null,
    errorSelector = null,
    failSilently = false,
    retries = 2
  } = options;

  try {
    await retry(async () => {
      await page.waitForSelector(selector, { timeout });
      await scrollIntoView(page, selector);
      await page.click(selector);
    }, retries, 350);

    if (errorSelector) {
      const visible = await page.evaluate(sel => {
        const el = document.querySelector(sel);
        if (!el) return false;
        const text = (el.innerText || '').trim();
        const style = window.getComputedStyle(el);
        return style.display !== 'none' && style.visibility !== 'hidden' && text !== '';
      }, errorSelector);

      if (visible) {
        const err = await page.$eval(errorSelector, el => (el.innerText || '').trim());
        fail('E-In', err);
      }
    }

    if (waitForSelector) {
      await page.waitForSelector(waitForSelector, { timeout });
    } else if (waitAfter > 0) {
      await sleep(waitAfter);
    }

    return true;
  } catch (error) {
    if (failSilently) return false;
    if (error.code) throw error;

    if (isDetachedLikeError(error)) {
      fail('E-In', `La página cambió durante la interacción con ${selector}.`);
    }

    fail('E-In', `Error al hacer clic en ${selector}: ${error.message}`);
  }
}

async function subirArchivo(page, selector, rutaArchivo, timeout = 10000) {
  if (!fs.existsSync(rutaArchivo)) {
    fail('E-Cert', `No existe el archivo ${rutaArchivo}`);
  }

  try {
    const inputFile = await page.waitForSelector(selector, { timeout });
    if (!inputFile) {
      fail('E-Cert', `No se encontró el input ${selector}`);
    }

    await inputFile.uploadFile(rutaArchivo);
    return true;
  } catch (error) {
    if (error.code) throw error;
    fail('E-Cert', `Error al subir archivo en ${selector}: ${error.message}`);
  }
}

async function escribirEnElemento(page, selector, texto, timeout = 10000, tiempoTotal = 1500) {
  try {
    await page.waitForSelector(selector, { timeout });

    const longitudTexto = texto?.length || 0;
    const delayEscritura = longitudTexto > 0 ? Math.max(20, Math.floor(tiempoTotal / longitudTexto)) : 0;

    await page.focus(selector);
    await page.evaluate(sel => {
      const el = document.querySelector(sel);
      if (el) el.value = '';
    }, selector);

    await page.type(selector, texto, { delay: delayEscritura });
    return true;
  } catch (error) {
    if (error.code) throw error;
    fail('E-In', `Error al escribir en ${selector}: ${error.message}`);
  }
}

async function obtenerTextoBody(page) {
	try {
	  return await retry(async () => {
		return await page.evaluate(() => document.body?.innerText || '');
	  }, 1, 300);
	} catch (error) {
	  if (
		isDetachedLikeError(error) ||
		String(error?.message || '').includes('Runtime.callFunctionOn timed out')
	  ) {
		return '';
	  }
	  return '';
	}
  }

async function validarPasswordCapturado(page, selector = '#privateKeyPassword') {
  const valor = await page.$eval(selector, el => (el.value || '').trim()).catch(() => '');
  if (!valor) {
    fail('E-In', 'La contraseña no se capturó correctamente antes del envío.');
  }
}

async function esperarResultadoLogin(page, timeout = 30000, interval = 1200) {
	const inicio = Date.now();
  
	while (Date.now() - inicio < timeout) {
	  try {
		const entro = await existeSelector(page, '#ctl00_MainContent_UpnlBusqueda', 1000);
		if (entro) return true;
  
		const bodyText = await obtenerTextoBody(page);
  
		if (
		  bodyText.includes('Certificado, clave privada o contraseña de clave privada inválidos') ||
		  bodyText.includes('Se ha alcanzado la cantidad máxima de sesiones permitidas') ||
		  bodyText.includes('Error: HTTP 500 Internal Server Error')
		) {
		  return true;
		}
	  } catch (error) {
		if (!isDetachedLikeError(error) &&
			!String(error?.message || '').includes('Runtime.callFunctionOn timed out')) {
		  throw error;
		}
	  }
  
	  await sleep(interval);
	}
  
	return false;
  }

async function enviarLoginSAT(page) {
  await validarPasswordCapturado(page);

  try {
    await elementoClick(page, '#submit', {
      timeout: 10000,
      waitAfter: 1200
    });
  } catch (error) {
    if (!isDetachedLikeError(error)) {
      throw error;
    }
    await sleep(1200);
  }

  const huboResultado = await esperarResultadoLogin(page, 30000);

  await verificarErroresInternos(page);
  await verificarCredenciales(page);
  await verificarBloqueoSesion(page);

  const entro = await existeSelector(page, '#ctl00_MainContent_UpnlBusqueda', 2500);
  if (entro) {
    return true;
  }

  if (!huboResultado) {
    const bodyText = await obtenerTextoBody(page);
    fail(
      'E-In',
      `Después de enviar credenciales no apareció la pantalla esperada del SAT. ${bodyText ? `Respuesta visible: ${bodyText.slice(0, 250)}` : ''}`.trim()
    );
  }

  fail('E-In', 'El SAT no mostró la pantalla de búsqueda después del login.');
}

async function seleccionarOpcion(page, selector, valor, options = {}) {
  const {
    timeout = 10000,
    waitAfter = 1200,
    label = selector,
    retries = 2
  } = options;

  try {
    await retry(async () => {
      await page.waitForSelector(selector, { timeout });
      await scrollIntoView(page, selector);

      const existeOpcion = await page.evaluate((sel, val) => {
        const select = document.querySelector(sel);
        if (!select) return false;
        return Array.from(select.options).some(opt => opt.value === val);
      }, selector, valor);

      if (!existeOpcion) {
        fail('E-In', `El valor ${valor} no está disponible en ${label}`);
      }

      await page.select(selector, valor);

      await page.evaluate(sel => {
        const event = new Event('change', { bubbles: true });
        const el = document.querySelector(sel);
        if (el) el.dispatchEvent(event);
      }, selector);
    }, retries, 350);

    await sleep(waitAfter);
    return true;
  } catch (error) {
    if (error.code) throw error;
    if (isDetachedLikeError(error)) {
      fail('E-In', `La página cambió mientras se seleccionaba ${label}.`);
    }
    fail('E-In', `Error al seleccionar ${label}: ${error.message}`);
  }
}

async function seleccionarDia(page, selector, inicio, fin) {
  if (Number.isNaN(inicio) || Number.isNaN(fin) || inicio <= 0 || fin <= 0 || inicio > fin) {
    fail('E-In', `Rango de días inválido: ${inicio} - ${fin}`);
  }

  await sleep(1500);

  if (todoElMes) {
    const paginas = await obtenerNumeroPaginas(page);
    if (paginas > limiteDePaginas) {
      resultados.isForDay = 1;
      await seleccionarDiasConPaginacion(page, selector, inicio, fin);
    } else {
      resultados.isForDay = 0;
      await seleccionarDiasSinPaginacion(page);
    }
  } else {
    resultados.isForDay = 1;
    await seleccionarDiasConPaginacion(page, selector, inicio, fin);
  }
}

async function obtenerNumeroPaginas(page) {
  const paginas = await page.$$('li.pg-normal a');
  return paginas.length;
}

async function clickPaginacionPorIndice(page, index, timeout = 8000) {
  try {
    await retry(async () => {
      await page.waitForSelector('li.pg-normal a', { timeout });

      const total = await page.$$eval('li.pg-normal a', els => els.length);
      if (index >= total) {
        fail('E-In', `Índice de paginación inválido: ${index}`);
      }

      const clicked = await page.evaluate(i => {
        const paginas = Array.from(document.querySelectorAll('li.pg-normal a'));
        const el = paginas[i];
        if (!el) return false;
        el.click();
        return true;
      }, index);

      if (!clicked) {
        throw new Error(`No fue posible clicar paginación ${index}`);
      }
    }, 2, 400);

    await sleep(1500);
  } catch (error) {
    if (error.code) throw error;
    if (isDetachedLikeError(error)) {
      fail('E-In', `La paginación cambió durante la navegación en el índice ${index}.`);
    }
    fail('E-In', `Error en paginación ${index}: ${error.message}`);
  }
}

async function seleccionarDiasConPaginacion(page, selector, inicio, fin) {
  for (let actual = inicio; actual <= fin; actual++) {
    const valor = String(actual).padStart(2, '0');

    await seleccionarOpcion(page, selector, valor, {
      timeout: 10000,
      label: 'Día',
      waitAfter: 1000
    });

    await elementoClick(page, '#ctl00_MainContent_BtnBusqueda', {
      timeout: 10000,
      waitAfter: 1800
    });

    resultados.diaOrPag = actual;

    await buscarBotonesDeDescarga(
      page,
      `fecha: ${actual}/${selectedMonth.padStart(2, '0')}/${selectedYear}`
    );
    logResultado();

    let paginaActual = 0;

    while (true) {
      const totalPaginas = await page.$$eval('li.pg-normal a', els => els.length).catch(() => 0);
      if (paginaActual >= totalPaginas) break;

      await clickPaginacionPorIndice(page, paginaActual);

      await buscarBotonesDeDescarga(
        page,
        `fecha: ${actual}/${selectedMonth.padStart(2, '0')}/${selectedYear}, página ${paginaActual + 2}`
      );
      logResultado();

      paginaActual++;
    }
  }
}

async function seleccionarDiasSinPaginacion(page) {
  const numPaginas = await page.$$eval('li.pg-normal a', els => els.length).catch(() => 0);
  resultados.totalPag = numPaginas;

  await buscarBotonesDeDescarga(page, `Página 1 de ${numPaginas + 1}`);
  logResultado();

  for (let actual = 0; actual < numPaginas; actual++) {
    resultados.diaOrPag = actual + 1;

    await clickPaginacionPorIndice(page, actual);

    await buscarBotonesDeDescarga(page, `Página ${actual + 2} de ${numPaginas + 1}`);
    logResultado();
  }
}

async function obtenerFilasDescargables(page) {
  return await page.$$eval('tr:not(tr tr)', filas => {
    const resultado = [];

    filas.forEach((fila, index) => {
      const style = fila.getAttribute('style') || '';
      if (style.includes('display: none')) return;

      const textos = Array.from(fila.querySelectorAll('td')).map(td => (td.innerText || '').trim());
      const contienePalabraProhibida = textos.some(texto =>
        texto.includes('Nómina') || texto.includes('Traslado')
      );

      if (contienePalabraProhibida) return;

      const boton = fila.querySelector('span#BtnDescarga');
      if (boton) {
        resultado.push(index);
      }
    });

    return resultado;
  });
}

async function clickBotonDescargaPorFila(page, filaIndex, timeout = 8000) {
  try {
    await retry(async () => {
      await page.waitForSelector('tr:not(tr tr)', { timeout });

      const clicked = await page.evaluate(index => {
        const filas = Array.from(document.querySelectorAll('tr:not(tr tr)'));
        const fila = filas[index];
        if (!fila) return false;

        const style = fila.getAttribute('style') || '';
        if (style.includes('display: none')) return false;

        const boton = fila.querySelector('span#BtnDescarga');
        if (!boton) return false;

        boton.click();
        return true;
      }, filaIndex);

      if (!clicked) {
        throw new Error(`No se pudo clicar botón de descarga en fila ${filaIndex}`);
      }
    }, 2, 400);

    await sleep(500);
  } catch (error) {
    if (error.code) throw error;
    if (isDetachedLikeError(error)) {
      fail('E-In', `La tabla cambió mientras se intentaba descargar la fila ${filaIndex}.`);
    }
    fail('E-In', `Error al descargar la fila ${filaIndex}: ${error.message}`);
  }
}

async function buscarBotonesDeDescarga(page, contexto = '') {
  const filasDescargables = await obtenerFilasDescargables(page);

  for (const filaIndex of filasDescargables) {
    const snapshotAntes = obtenerSnapshotArchivos(downloadPath);

    try {
      await clickBotonDescargaPorFila(page, filaIndex);
    } catch (error) {
      if (isDetachedLikeError(error)) {
        await sleep(500);
        await clickBotonDescargaPorFila(page, filaIndex);
      } else {
        throw error;
      }
    }

    await verificarLimiteDescargasSAT(page);

    const descargado = await esperarDescarga(downloadPath, snapshotAntes, 30000);
    if (!descargado) {
      fail('E-In', `No se detectó descarga completada en ${contexto}`);
    }

    resultados.descargados++;
    await sleep(250);
  }
}

function obtenerSnapshotArchivos(dir) {
  if (!fs.existsSync(dir)) return new Set();
  return new Set(fs.readdirSync(dir));
}

async function esperarDescarga(downloadDir, snapshotAntes = new Set(), timeout = 30000, interval = 500) {
  const inicio = Date.now();

  while (Date.now() - inicio < timeout) {
    const archivos = fs.existsSync(downloadDir) ? fs.readdirSync(downloadDir) : [];
    const nuevos = archivos.filter(name => !snapshotAntes.has(name));

    const archivoCompleto = nuevos.find(name => !name.endsWith('.crdownload'));
    const sigueDescargando = archivos.some(name => name.endsWith('.crdownload'));

    if (archivoCompleto) {
      const rutaArchivo = path.join(downloadDir, archivoCompleto);

      try {
        const stat = fs.statSync(rutaArchivo);
        if (stat.size > 0) {
          return archivoCompleto;
        }
      } catch (_) {}
    }

    if (!sigueDescargando && nuevos.length > 0) {
      const candidatos = nuevos.filter(name => !name.endsWith('.crdownload'));
      if (candidatos.length > 0) {
        return candidatos[0];
      }
    }

    await sleep(interval);
  }

  return null;
}

async function comprobarRFC(page, selector, expectedRfc, timeout = 10000) {
  try {
    await page.waitForSelector(selector, { timeout });

    const rfcOnPage = await page.$eval(selector, el => (el.value || '').trim());

    if (expectedRfc !== rfcOnPage) {
      fail('E-Rfc', `RFC esperado: ${expectedRfc}, RFC encontrado: ${rfcOnPage}`);
    }

    return true;
  } catch (error) {
    if (error.code) throw error;
    fail('E-Rfc', `No fue posible validar RFC: ${error.message}`);
  }
}

async function verificarErroresInternos(page) {
  await sleep(1000);

  const mensaje = await page.evaluate(() => {
    const bodyText = document.body?.innerText || '';
    return bodyText.includes('Error: HTTP 500 Internal Server Error')
      ? 'HTTP 500 Internal Server Error'
      : null;
  });

  if (mensaje) {
    fail('E-Portal', mensaje);
  }
}

async function verificarBloqueoSesion(page) {
  const mensajeBloqueo = await page.evaluate(() => {
    const posiblesMensajes = Array.from(document.querySelectorAll('div, span, p'))
      .map(el => (el.innerText || '').trim())
      .filter(texto =>
        texto.includes('Se ha alcanzado la cantidad máxima de sesiones permitidas')
      );

    return posiblesMensajes.length > 0 ? posiblesMensajes[0] : null;
  });

  if (mensajeBloqueo) {
    fail('E-Sesion', mensajeBloqueo);
  }
}

async function verificarLimiteDescargasSAT(page) {
  const mensajeLimite = await page.evaluate(() => {
    const elementos = Array.from(document.querySelectorAll('div, span, p'));
    return elementos
      .map(el => (el.innerText || '').trim())
      .find(texto =>
        texto.includes('Ya no puedes descargar más documentos') ||
        texto.includes('únicamente se permite descargar un máximo de 2,000')
      );
  });

  if (mensajeLimite) {
    fail('E_Desc', mensajeLimite);
  }
}

async function verificarCredenciales(page) {
  const mensaje = await page.evaluate(() => {
    const elementos = Array.from(document.querySelectorAll('div, span, p'));
    return elementos
      .map(el => (el.innerText || '').trim())
      .find(texto =>
        texto.includes('Certificado, clave privada o contraseña de clave privada inválidos, inténtelo nuevamente.')
      );
  });

  if (mensaje) {
    fail('E-credenciales', mensaje);
  }
}