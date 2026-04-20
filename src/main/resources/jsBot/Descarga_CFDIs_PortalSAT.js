const puppeteer = require('puppeteer');
const path = require('path');
const fs = require('fs');

const paginaPrincipal = 'https://portalcfdi.facturaelectronica.sat.gob.mx/';
const args = process.argv.slice(2);

const rutaCert = args[0];
const rutaKey = args[1];
const passwordFiel = args[2];
const selectedYear = String(args[3] || '');
const selectedMonth = String(args[4] || '').padStart(2, '0');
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
  error: '',
  detail: ''
};

const CONFIG = {
  DEFAULT_TIMEOUT: 30000,
  NAV_TIMEOUT: 45000,
  DOWNLOAD_TIMEOUT: 120000,
  RETRIES: 3,
  RETRY_WAIT_MS: 700,
  MAX_PAGINAS_SEGURAS: 20,
  TABLE_SIGNATURE_MAX: 2500
};

function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

function fail(code, detail = '') {
  const err = new Error(code);
  err.code = code;
  err.detail = detail;
  throw err;
}

function nowTs() {
  return new Date().toISOString().replace(/[:.]/g, '-');
}

function isDetachedLikeError(error) {
  const msg = String(error?.message || '').toLowerCase();
  return (
    msg.includes('detached') ||
    msg.includes('node is detached') ||
    msg.includes('execution context was destroyed') ||
    msg.includes('cannot find context with specified id') ||
    msg.includes('context destroyed')
  );
}

function isProtocolTimeoutError(error) {
  const msg = String(error?.message || '').toLowerCase();
  return (
    msg.includes('runtime.callfunctionon timed out') ||
    msg.includes('protocol timeout') ||
    msg.includes('protocoltimeout') ||
    msg.includes('timed out')
  );
}

function isRetriableError(error) {
  return isDetachedLikeError(error) || isProtocolTimeoutError(error);
}

function setResultadoError(error) {
  const rawMessage = String(error?.message || '').trim();
  const rawDetail = String(error?.detail || '').trim();

  if (isRetriableError(error)) {
    resultados.error = 'E-In';
    resultados.detail =
      rawDetail ||
      rawMessage ||
      'La página cambió o tardó demasiado durante una operación del navegador.';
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

async function retry(action, retries = CONFIG.RETRIES, waitMs = CONFIG.RETRY_WAIT_MS) {
  let lastError;
  for (let i = 0; i <= retries; i++) {
    try {
      return await action(i);
    } catch (error) {
      lastError = error;
      if (!isRetriableError(error) || i === retries) break;
      await sleep(waitMs * (i + 1));
    }
  }
  throw lastError;
}

async function dumpDebug(page, prefix = 'fallo') {
  if (!page) return;
  try {
    const ts = nowTs();
    const html = await page.content().catch(() => '');
    const bodyText = await obtenerTextoBody(page).catch(() => '');
    const url = page.url?.() || '';

    fs.writeFileSync(path.join(downloadPath, `${prefix}-${ts}.html`), html, 'utf8');
    fs.writeFileSync(path.join(downloadPath, `${prefix}-${ts}.txt`), `${url}\n\n${bodyText}`, 'utf8');

    await page.screenshot({
      path: path.join(downloadPath, `${prefix}-${ts}.png`),
      fullPage: true
    }).catch(() => {});
  } catch (_) {}
}

(async () => {
  let browser;
  let page;

  try {
    ({ browser, page } = await iniciarNavegador());

    await abrirPagina(page);
    await abrirAccesoFiel(page);

    await subirArchivo(page, '#fileCertificate', path.resolve(rutaCert));
    await validarArchivoCargado(page, '#fileCertificate', path.basename(rutaCert));

    await subirArchivo(page, '#filePrivateKey', path.resolve(rutaKey));
    await validarArchivoCargado(page, '#filePrivateKey', path.basename(rutaKey));

    await escribirEnElemento(page, '#privateKeyPassword', passwordFiel);
    await validarFormularioFielListo(page, rutaCert, rutaKey, rfc);

    await enviarLoginSAT(page);

    await clickSeguro(page, 'a[title="Facturas Recibidas"]', {
      timeout: 15000,
      waitForStable: true
    });

    await clickSeguro(page, '#ctl00_MainContent_RdoFechas', {
      timeout: 15000,
      waitForStable: true
    });

    await seleccionarOpcion(page, '#DdlAnio', selectedYear, {
      timeout: 15000,
      label: 'Año'
    });

    await seleccionarOpcion(page, '#ctl00_MainContent_CldFecha_DdlMes', selectedMonth, {
      timeout: 15000,
      label: 'Mes'
    });

    await ejecutarBusqueda(page);
    await seleccionarDia(page, '#ctl00_MainContent_CldFecha_DdlDia', diaInicio, diaFin);
  } catch (error) {
    if (page) {
      await dumpDebug(page, 'fallo');
    }
    setResultadoError(error);
    logResultado();
  } finally {
    if (page) {
      try {
        if (String(page.url()).includes('ConsultaReceptor.aspx')) {
          const closeExists = await existeSelector(page, '#anchorClose', 1500);
          if (closeExists) {
            await clickSeguro(page, '#anchorClose', {
              timeout: 5000,
              failSilently: true,
              waitForStable: false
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
    protocolTimeout: 180000,
    args: [
      '--disable-extensions',
      '--disable-dev-shm-usage',
      '--no-sandbox',
      '--disable-setuid-sandbox'
    ]
  });

  const page = await browser.newPage();

  await page.setViewport({ width: 1366, height: 900 });
  await page.setDefaultTimeout(CONFIG.DEFAULT_TIMEOUT);
  await page.setDefaultNavigationTimeout(CONFIG.NAV_TIMEOUT);

  await page.setUserAgent(
    'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36'
  );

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

async function abrirPagina(page, url = paginaPrincipal) {
  let ultimoError = null;

  for (let intento = 1; intento <= 3; intento++) {
    try {
      await page.goto(url, {
        waitUntil: 'domcontentloaded',
        timeout: CONFIG.NAV_TIMEOUT
      });

      await page.waitForSelector('#buttonFiel', {
        timeout: 15000,
        visible: true
      });

      await esperarPortalEstableLigero(page, 5000).catch(() => {});
      return true;
    } catch (error) {
      ultimoError = error;
      if (intento < 3) await sleep(1000 * intento);
    }
  }

  fail('E-NoAcceso', ultimoError?.message || `No se pudo acceder a ${url}`);
}

async function scrollIntoView(page, selector) {
  try {
    await page.evaluate(sel => {
      const el = document.querySelector(sel);
      if (el) {
        el.scrollIntoView({ behavior: 'auto', block: 'center', inline: 'center' });
      }
    }, selector);
  } catch (error) {
    if (!isRetriableError(error)) throw error;
  }
}

async function esperarPortalEstableLigero(page, timeout = 8000) {
  await page.waitForFunction(() => {
    const ready = ['interactive', 'complete'].includes(document.readyState);

    let aspNetIdle = true;
    try {
      if (window.Sys && Sys.WebForms && Sys.WebForms.PageRequestManager) {
        aspNetIdle = !Sys.WebForms.PageRequestManager.getInstance().get_isInAsyncPostBack();
      }
    } catch (_) {}

    return ready && aspNetIdle;
  }, {
    timeout,
    polling: 250
  });
}

async function esperarPortalEstablePesado(page, timeout = 30000) {
  await page.waitForFunction(() => {
    const ready = ['interactive', 'complete'].includes(document.readyState);

    let aspNetIdle = true;
    try {
      if (window.Sys && Sys.WebForms && Sys.WebForms.PageRequestManager) {
        aspNetIdle = !Sys.WebForms.PageRequestManager.getInstance().get_isInAsyncPostBack();
      }
    } catch (_) {}

    const overlaySelectors = ['#updateProgress', '.blockUI', '.loading', '.spinner'];

    const hayOverlay = overlaySelectors.some(sel => {
      const el = document.querySelector(sel);
      if (!el) return false;
      const style = window.getComputedStyle(el);
      return style.display !== 'none' && style.visibility !== 'hidden';
    });

    return ready && aspNetIdle && !hayOverlay;
  }, {
    timeout,
    polling: 300
  });
}

async function obtenerFirmaTabla(page) {
  try {
    return await page.evaluate(maxLen => {
      const tabla =
        document.querySelector('#ctl00_MainContent_PnlResultados') ||
        document.querySelector('#ctl00_MainContent_UpnlBusqueda') ||
        document.querySelector('table');

      return tabla ? (tabla.innerText || '').replace(/\s+/g, ' ').trim().slice(0, maxLen) : '';
    }, CONFIG.TABLE_SIGNATURE_MAX);
  } catch (_) {
    return '';
  }
}

async function esperarCambioTabla(page, firmaAnterior, timeout = 25000) {
  try {
    await page.waitForFunction(prev => {
      const tabla =
        document.querySelector('#ctl00_MainContent_PnlResultados') ||
        document.querySelector('#ctl00_MainContent_UpnlBusqueda') ||
        document.querySelector('table');

      const actual = tabla ? (tabla.innerText || '').replace(/\s+/g, ' ').trim().slice(0, 2500) : '';
      return actual !== prev;
    }, { timeout, polling: 400 }, firmaAnterior);
    return true;
  } catch (_) {
    return false;
  }
}

async function clickSeguro(page, selector, options = {}) {
  const {
    timeout = 10000,
    failSilently = false,
    waitForStable = true,
    waitForSelector = null,
    errorSelector = null
  } = options;

  try {
    const firmaAntes = await obtenerFirmaTabla(page);

    await retry(async () => {
      await page.waitForSelector(selector, {
        timeout,
        visible: true
      });

      await scrollIntoView(page, selector);

      await page.evaluate(sel => {
        const el = document.querySelector(sel);
        if (!el) throw new Error(`No se encontró ${sel}`);
      }, selector);

      try {
        await page.click(selector, { delay: 60 });
      } catch (_) {
        await page.$eval(selector, el => el.click());
      }
    }, 2, 500);

    if (waitForStable) {
      await Promise.race([
        esperarPortalEstablePesado(page, Math.max(timeout, 12000)).catch(() => null),
        esperarCambioTabla(page, firmaAntes, Math.max(timeout, 12000)).catch(() => null),
        sleep(1200)
      ]);
    }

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
    }

    return true;
  } catch (error) {
    if (failSilently) return false;
    if (error.code) throw error;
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
    await sleep(400);
    return true;
  } catch (error) {
    if (error.code) throw error;
    fail('E-Cert', `Error al subir archivo en ${selector}: ${error.message}`);
  }
}

async function validarArchivoCargado(page, selector, nombreEsperado) {
  const valor = await page.$eval(selector, el => el.value || '').catch(() => '');
  if (!valor) {
    fail('E-Cert', `El archivo ${nombreEsperado} no quedó cargado en ${selector}.`);
  }
  return true;
}

async function escribirEnElemento(page, selector, texto, timeout = 10000, tiempoTotal = 1400) {
  try {
    await page.waitForSelector(selector, { timeout, visible: true });

    const longitudTexto = texto?.length || 0;
    const delayEscritura = longitudTexto > 0
      ? Math.max(15, Math.floor(tiempoTotal / longitudTexto))
      : 0;

    await page.focus(selector);
    await page.evaluate(sel => {
      const el = document.querySelector(sel);
      if (el) el.value = '';
    }, selector);

    await page.type(selector, texto, { delay: delayEscritura });

    await page.waitForFunction(sel => {
      const el = document.querySelector(sel);
      return !!el && String(el.value || '').length > 0;
    }, { timeout: 5000 }, selector);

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
  } catch (_) {
    return '';
  }
}

async function validarPasswordCapturado(page, selector = '#privateKeyPassword') {
  const valor = await page.$eval(selector, el => (el.value || '').trim()).catch(() => '');
  if (!valor) {
    fail('E-In', 'La contraseña no se capturó correctamente antes del envío.');
  }
}

async function obtenerEstadoAccesoFiel(page, includeBodyText = false) {
  return await page.evaluate((includeBodyText) => {
    const bodyText = includeBodyText ? (document.body?.innerText || '') : '';

    const hasButtonFiel = !!document.querySelector('#buttonFiel');
    const hasLoginForm = !!document.querySelector('#IDPLogin');
    const hasCaptcha = !!document.querySelector('#userCaptcha');
    const hasPasswordLogin = !!document.querySelector('#password');

    const hasPrivateKeyPassword = !!document.querySelector('#privateKeyPassword');
    const hasCertificate = !!document.querySelector('#fileCertificate');
    const hasPrivateKey = !!document.querySelector('#filePrivateKey');
    const hasFielSubmit = !!document.querySelector('#submit');

    return {
      hasButtonFiel,
      hasLoginForm,
      hasCaptcha,
      hasPasswordLogin,
      hasPrivateKeyPassword,
      hasCertificate,
      hasPrivateKey,
      hasFielSubmit,
      bodyText
    };
  }, includeBodyText);
}

function estaPantallaInicialFiel(estado) {
  return Boolean(
    estado?.hasButtonFiel &&
    estado?.hasLoginForm &&
    estado?.hasCaptcha &&
    estado?.hasPasswordLogin &&
    !estado?.hasPrivateKeyPassword &&
    !estado?.hasCertificate &&
    !estado?.hasPrivateKey
  );
}

function estaFormularioFielListo(estado) {
  return Boolean(
    estado?.hasPrivateKeyPassword ||
    estado?.hasCertificate ||
    estado?.hasPrivateKey
  );
}

async function clickAccesoFielRobusto(page, timeout = 10000) {
  await page.waitForSelector('#buttonFiel', { timeout, visible: true });
  await scrollIntoView(page, '#buttonFiel');

  const estrategias = [
    async () => {
      await page.click('#buttonFiel', { delay: 30 });
    },
    async () => {
      await page.$eval('#buttonFiel', el => el.click());
    },
    async () => {
      await page.evaluate(() => {
        const boton = document.querySelector('#buttonFiel');
        if (!boton) throw new Error('No se encontró #buttonFiel');
        boton.dispatchEvent(new MouseEvent('mousedown', { bubbles: true }));
        boton.dispatchEvent(new MouseEvent('mouseup', { bubbles: true }));
        boton.dispatchEvent(new MouseEvent('click', { bubbles: true }));
      });
    }
  ];

  let ultimoError = null;

  for (let i = 0; i < estrategias.length; i++) {
    try {
      await estrategias[i]();

      await Promise.race([
        esperarPortalEstableLigero(page, 3500).catch(() => null),
        sleep(900 + (i * 250))
      ]);

      const estado = await obtenerEstadoAccesoFiel(page, false);

      if (estaFormularioFielListo(estado)) return true;
      if (!estaPantallaInicialFiel(estado)) return true;
    } catch (error) {
      ultimoError = error;
      if (!isRetriableError(error) && i === estrategias.length - 1) {
        throw error;
      }
    }
  }

  if (ultimoError && !isRetriableError(ultimoError)) {
    throw ultimoError;
  }

  return false;
}

async function esperarFormularioFiel(page, timeout = 12000, interval = 400) {
  const inicio = Date.now();

  while (Date.now() - inicio < timeout) {
    try {
      const listo = await page.evaluate(() => {
        return !!(
          document.querySelector('#privateKeyPassword') &&
          document.querySelector('#fileCertificate') &&
          document.querySelector('#filePrivateKey') &&
          document.querySelector('#submit')
        );
      });

      if (listo) {
        const estado = await obtenerEstadoAccesoFiel(page, false).catch(() => ({}));
        return { listo: true, estado };
      }
    } catch (error) {
      if (!isRetriableError(error)) throw error;
    }

    await sleep(interval);
  }

  const estadoFinal = await obtenerEstadoAccesoFiel(page, true).catch(() => ({ bodyText: '' }));
  return { listo: false, estado: estadoFinal };
}

async function abrirAccesoFiel(page) {
  const estadoAntes = await obtenerEstadoAccesoFiel(page, false).catch(() => ({ bodyText: '' }));

  if (estaFormularioFielListo(estadoAntes)) {
    return true;
  }

  await clickAccesoFielRobusto(page);

  let resultado = await esperarFormularioFiel(page);
  if (resultado.listo) {
    return true;
  }

  if (estaPantallaInicialFiel(resultado.estado)) {
    await sleep(700);
    await clickAccesoFielRobusto(page);
    resultado = await esperarFormularioFiel(page);

    if (resultado.listo) {
      return true;
    }
  }

  const estadoFinal = resultado.estado || await obtenerEstadoAccesoFiel(page, true).catch(() => ({ bodyText: '' }));
  const bodyText = (estadoFinal.bodyText || '').replace(/\s+/g, ' ').trim();

  if (estaPantallaInicialFiel(estadoFinal)) {
    fail(
      'E-In',
      `Se intentó seleccionar acceso con e.firma, pero el SAT siguió mostrando la pantalla inicial. ${bodyText ? `Respuesta visible: ${bodyText.slice(0, 300)}` : ''}`.trim()
    );
  }

  fail(
    'E-In',
    `Después de seleccionar acceso con e.firma no apareció el formulario esperado. ${bodyText ? `Respuesta visible: ${bodyText.slice(0, 300)}` : ''}`.trim()
  );
}

async function validarFormularioFielListo(page, rutaCertLocal, rutaKeyLocal, expectedRfc) {
  const [tieneCer, tieneKey, tienePassword, tieneSubmit] = await Promise.all([
    existeSelector(page, '#fileCertificate', 2000),
    existeSelector(page, '#filePrivateKey', 2000),
    existeSelector(page, '#privateKeyPassword', 2000),
    existeSelector(page, '#submit', 2000)
  ]);

  if (!tieneCer || !tieneKey || !tienePassword || !tieneSubmit) {
    fail('E-In', 'El formulario de e.firma no está completo antes del envío.');
  }

  await validarArchivoCargado(page, '#fileCertificate', path.basename(rutaCertLocal));
  await validarArchivoCargado(page, '#filePrivateKey', path.basename(rutaKeyLocal));
  await comprobarRFC(page, '#rfc', expectedRfc);
  await validarPasswordCapturado(page);

  const bodyText = await obtenerTextoBody(page);
  if (bodyText.includes('Certificado, clave privada o contraseña de clave privada inválidos')) {
    fail('E-credenciales', bodyText.slice(0, 300));
  }

  return true;
}

async function esperarResultadoLogin(page, timeout = 25000, interval = 800) {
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
      if (!isRetriableError(error)) throw error;
    }

    await sleep(interval);
  }

  return false;
}

async function enviarLoginSAT(page) {
  await validarPasswordCapturado(page);

  const firmaAntes = await obtenerFirmaTabla(page).catch(() => '');

  try {
    await clickSeguro(page, '#submit', {
      timeout: 12000,
      waitForStable: false
    });
  } catch (error) {
    if (!isRetriableError(error)) throw error;
    await sleep(1000);
  }

  await Promise.race([
    esperarPortalEstableLigero(page, 7000).catch(() => null),
    esperarCambioTabla(page, firmaAntes, 12000).catch(() => null),
    sleep(1200)
  ]);

  const huboResultado = await esperarResultadoLogin(page, 25000);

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
    label = selector
  } = options;

  try {
    await retry(async () => {
      await page.waitForSelector(selector, { timeout, visible: true });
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
        const el = document.querySelector(sel);
        if (!el) return;
        el.dispatchEvent(new Event('input', { bubbles: true }));
        el.dispatchEvent(new Event('change', { bubbles: true }));
      }, selector);
    }, 2, 500);

    await esperarPortalEstablePesado(page, 15000).catch(() => {});
    return true;
  } catch (error) {
    if (error.code) throw error;
    if (isRetriableError(error)) {
      fail('E-In', `La página cambió mientras se seleccionaba ${label}.`);
    }
    fail('E-In', `Error al seleccionar ${label}: ${error.message}`);
  }
}

async function ejecutarBusqueda(page) {
  const firmaAntes = await obtenerFirmaTabla(page);

  await clickSeguro(page, '#ctl00_MainContent_BtnBusqueda', {
    timeout: 15000,
    waitForStable: false
  });

  await Promise.race([
    esperarCambioTabla(page, firmaAntes, 25000),
    esperarPortalEstablePesado(page, 25000),
    sleep(2500)
  ]);

  await verificarErroresInternos(page);
  await verificarCredenciales(page);
}

async function seleccionarDia(page, selector, inicio, fin) {
  if (Number.isNaN(inicio) || Number.isNaN(fin) || inicio <= 0 || fin <= 0 || inicio > fin) {
    fail('E-In', `Rango de días inválido: ${inicio} - ${fin}`);
  }

  await esperarPortalEstablePesado(page, 12000).catch(() => {});

  if (todoElMes) {
    const paginas = await obtenerNumeroPaginas(page);
    if (paginas > CONFIG.MAX_PAGINAS_SEGURAS) {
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
  try {
    const visibles = await page.$$eval('li.pg-normal a', els =>
      els
        .map(el => {
          const text = (el.textContent || '').trim();
          const visible = !!(el.offsetWidth || el.offsetHeight || el.getClientRects().length);
          return { text, visible };
        })
        .filter(x => x.visible && /^\d+$/.test(x.text))
    );

    const nums = visibles.map(v => parseInt(v.text, 10)).filter(n => !Number.isNaN(n));
    return nums.length ? Math.max(...nums) - 1 : 0;
  } catch (_) {
    return 0;
  }
}

async function obtenerPaginasVisibles(page) {
  return await page.$$eval('li.pg-normal a', els =>
    els
      .map(el => {
        const text = (el.textContent || '').trim();
        const visible = !!(el.offsetWidth || el.offsetHeight || el.getClientRects().length);
        return { text, visible };
      })
      .filter(x => x.visible)
  ).catch(() => []);
}

async function clickPaginacionPorNumero(page, numeroPagina, timeout = 12000) {
  const objetivo = String(numeroPagina);

  try {
    const firmaAntes = await obtenerFirmaTabla(page);

    await retry(async () => {
      await page.waitForSelector('li.pg-normal a', { timeout });

      const clicked = await page.evaluate(target => {
        const links = Array.from(document.querySelectorAll('li.pg-normal a'));
        const link = links.find(a => (a.textContent || '').trim() === target);
        if (!link) return false;
        link.click();
        return true;
      }, objetivo);

      if (!clicked) {
        throw new Error(`No fue posible clicar la página ${objetivo}`);
      }
    }, 2, 600);

    await Promise.race([
      esperarCambioTabla(page, firmaAntes, 25000),
      esperarPortalEstablePesado(page, 25000),
      sleep(2000)
    ]);

    return true;
  } catch (error) {
    if (error.code) throw error;
    if (isRetriableError(error)) {
      fail('E-In', `La paginación cambió durante la navegación a la página ${objetivo}.`);
    }
    fail('E-In', `Error en paginación ${objetivo}: ${error.message}`);
  }
}

async function seleccionarDiasConPaginacion(page, selector, inicio, fin) {
  for (let actual = inicio; actual <= fin; actual++) {
    const valor = String(actual).padStart(2, '0');

    await seleccionarOpcion(page, selector, valor, {
      timeout: 15000,
      label: 'Día'
    });

    await ejecutarBusqueda(page);

    resultados.diaOrPag = actual;

    await buscarBotonesDeDescarga(
      page,
      `fecha: ${actual}/${selectedMonth}/${selectedYear}, página 1`
    );
    logResultado();

    let paginaActual = 2;

    while (true) {
      const paginas = await obtenerPaginasVisibles(page);
      const existePagina = paginas.some(p => p.text === String(paginaActual));

      if (!existePagina) break;

      await clickPaginacionPorNumero(page, paginaActual);

      await buscarBotonesDeDescarga(
        page,
        `fecha: ${actual}/${selectedMonth}/${selectedYear}, página ${paginaActual}`
      );
      logResultado();

      paginaActual++;
    }
  }
}

async function seleccionarDiasSinPaginacion(page) {
  const numPaginas = await obtenerNumeroPaginas(page);
  resultados.totalPag = numPaginas;

  resultados.diaOrPag = 1;
  await buscarBotonesDeDescarga(page, `Página 1 de ${numPaginas + 1}`);
  logResultado();

  for (let actual = 2; actual <= numPaginas + 1; actual++) {
    resultados.diaOrPag = actual;

    await clickPaginacionPorNumero(page, actual);
    await buscarBotonesDeDescarga(page, `Página ${actual} de ${numPaginas + 1}`);
    logResultado();
  }
}

async function obtenerFilasDescargables(page) {
  return await page.$$eval('tr', filas => {
    const resultado = [];

    filas.forEach(fila => {
      const style = fila.getAttribute('style') || '';
      if (style.includes('display: none')) return;

      const celdas = Array.from(fila.querySelectorAll(':scope > td'));
      if (!celdas.length) return;

      const textos = celdas.map(td => (td.innerText || '').trim());
      const contienePalabraProhibida = textos.some(texto =>
        texto.includes('Nómina') || texto.includes('Traslado')
      );
      if (contienePalabraProhibida) return;

      const boton = fila.querySelector('span#BtnDescarga');
      if (!boton) return;

      const key = textos.join(' | ').replace(/\s+/g, ' ').trim();
      if (!key) return;

      resultado.push({
        key,
        preview: key.slice(0, 220)
      });
    });

    return resultado;
  });
}

async function clickBotonDescargaPorClave(page, filaKey, timeout = 10000) {
  try {
    await retry(async () => {
      await page.waitForSelector('tr', { timeout });

      const clicked = await page.evaluate(key => {
        const filas = Array.from(document.querySelectorAll('tr'));

        for (const fila of filas) {
          const style = fila.getAttribute('style') || '';
          if (style.includes('display: none')) continue;

          const celdas = Array.from(fila.querySelectorAll(':scope > td'));
          if (!celdas.length) continue;

          const textos = celdas.map(td => (td.innerText || '').trim());
          const actualKey = textos.join(' | ').replace(/\s+/g, ' ').trim();

          if (actualKey !== key) continue;

          const boton = fila.querySelector('span#BtnDescarga');
          if (!boton) return false;

          boton.click();
          return true;
        }

        return false;
      }, filaKey);

      if (!clicked) {
        throw new Error('No se pudo localizar nuevamente la fila para descargar.');
      }
    }, 2, 500);

    await sleep(700);
  } catch (error) {
    if (error.code) throw error;
    if (isRetriableError(error)) {
      fail('E-In', 'La tabla cambió mientras se intentaba descargar un XML.');
    }
    fail('E-In', `Error al descargar una fila: ${error.message}`);
  }
}

async function buscarBotonesDeDescarga(page, contexto = '') {
  const filasDescargables = await obtenerFilasDescargables(page);

  for (const fila of filasDescargables) {
    const snapshotAntes = obtenerSnapshotArchivos(downloadPath);

    try {
      await clickBotonDescargaPorClave(page, fila.key);
    } catch (error) {
      if (isRetriableError(error)) {
        await sleep(600);
        await clickBotonDescargaPorClave(page, fila.key);
      } else {
        throw error;
      }
    }

    await verificarLimiteDescargasSAT(page);

    const descargado = await esperarDescarga(downloadPath, snapshotAntes, CONFIG.DOWNLOAD_TIMEOUT, 700);
    if (!descargado) {
      fail('E-In', `No se detectó descarga completada en ${contexto}. Fila: ${fila.preview}`);
    }

    resultados.descargados++;
    await sleep(300);
  }
}

function obtenerSnapshotArchivos(dir) {
  if (!fs.existsSync(dir)) return new Set();

  const listado = fs.readdirSync(dir).map(name => {
    const fullPath = path.join(dir, name);
    try {
      const stat = fs.statSync(fullPath);
      return `${name}|${stat.size}|${stat.mtimeMs}`;
    } catch (_) {
      return `${name}|0|0`;
    }
  });

  return new Set(listado);
}

function obtenerEstadoArchivos(dir) {
  if (!fs.existsSync(dir)) return [];

  return fs.readdirSync(dir).map(name => {
    const fullPath = path.join(dir, name);
    let size = 0;
    let mtimeMs = 0;

    try {
      const stat = fs.statSync(fullPath);
      size = stat.size;
      mtimeMs = stat.mtimeMs;
    } catch (_) {}

    return { name, size, mtimeMs };
  });
}

async function esperarDescarga(downloadDir, snapshotAntes = new Set(), timeout = CONFIG.DOWNLOAD_TIMEOUT, interval = 700) {
  const inicio = Date.now();
  let ultimoArchivoDetectado = null;
  let ultimoTamanoDetectado = -1;
  let estabilidad = 0;

  while (Date.now() - inicio < timeout) {
    const archivos = obtenerEstadoArchivos(downloadDir);

    const nuevos = archivos.filter(a => {
      const key = `${a.name}|${a.size}|${a.mtimeMs}`;
      return !snapshotAntes.has(key);
    });

    const crdownloads = nuevos.filter(a => a.name.endsWith('.crdownload'));
    const candidatos = nuevos.filter(a => !a.name.endsWith('.crdownload'));

    if (candidatos.length > 0) {
      const candidato = candidatos.sort((a, b) => {
        if (b.mtimeMs !== a.mtimeMs) return b.mtimeMs - a.mtimeMs;
        return b.size - a.size;
      })[0];

      if (
        ultimoArchivoDetectado === candidato.name &&
        ultimoTamanoDetectado === candidato.size &&
        candidato.size > 0
      ) {
        estabilidad++;
      } else {
        ultimoArchivoDetectado = candidato.name;
        ultimoTamanoDetectado = candidato.size;
        estabilidad = 1;
      }

      if (estabilidad >= 4) {
        return candidato.name;
      }
    }

    if (crdownloads.length > 0) {
      estabilidad = 0;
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
  await sleep(500);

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

async function verificarLimiteDescargasSAT(page, timeout = 5000, interval = 500) {
  const inicio = Date.now();

  while (Date.now() - inicio < timeout) {
    const mensajeLimite = await page.evaluate(() => {
      const elementos = Array.from(document.querySelectorAll('div, span, p'));
      return elementos
        .map(el => (el.innerText || '').trim())
        .find(texto =>
          texto.includes('Ya no puedes descargar más documentos') ||
          texto.includes('únicamente se permite descargar un máximo de 2,000') ||
          texto.includes('máximo de 2,000') ||
          texto.includes('maximo de 2,000') ||
          texto.includes('máximo de 2000') ||
          texto.includes('maximo de 2000')
        );
    });

    if (mensajeLimite) {
      fail('E-Desc', mensajeLimite);
    }

    await sleep(interval);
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