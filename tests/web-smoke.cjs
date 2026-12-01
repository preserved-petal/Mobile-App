const { chromium } = require('playwright');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const http = require('node:http');
const root = path.resolve(__dirname, '../web');
const output = path.resolve(__dirname, '../qa-output');
fs.mkdirSync(output, { recursive: true });
const types = { '.html':'text/html', '.css':'text/css', '.js':'text/javascript', '.json':'application/json', '.woff2':'font/woff2', '.jpg':'image/jpeg', '.png':'image/png' };
(async () => {
  const server = http.createServer((req,res) => {
    let file = path.join(root,decodeURIComponent(req.url.split('?')[0]));
    if (fs.existsSync(file) && fs.statSync(file).isDirectory()) file = path.join(file,'index.html');
    if (!file.startsWith(root + path.sep) || !fs.existsSync(file)) { res.writeHead(404); return res.end(); }
    res.setHeader('Content-Type',types[path.extname(file)] || 'application/octet-stream');
    fs.createReadStream(file).pipe(res);
  });
  await new Promise(resolve => server.listen(0,'127.0.0.1',resolve));
  const base = `http://127.0.0.1:${server.address().port}/`;
  let browser;
  try {
    browser = await chromium.launch({ headless:true });
    const context = await browser.newContext({ viewport:{width:1440,height:1000} });
    const page = await context.newPage();
    const errors=[], failed=[];
    page.on('pageerror',e=>errors.push(e.message));
    page.on('response',r=>{ if(r.status()>=400) failed.push([r.status(),r.url()]); });
    await page.goto(base,{waitUntil:'networkidle'});
    await page.evaluate(()=>document.fonts.ready);
    assert.match(await page.title(),/FormatiQs/);
    await page.screenshot({path:path.join(output,'home-desktop.png')});
    assert.match(await page.locator('body').innerText(),/Elevate Your/);
    await page.getByRole('button',{name:'Preferences',exact:true}).click();
    await page.getByLabel('Optional analytics').check();
    await page.getByRole('button',{name:'Save preferences',exact:true}).click();
    assert.equal(await page.locator('#replica-cookie-panel').isVisible(),false);
    await page.getByRole('button',{name:'Toggle theme',exact:true}).click();
    assert.ok(await page.locator('html').evaluate(e=>e.classList.contains('dark')));
    await page.reload({waitUntil:'networkidle'});
    assert.ok(await page.locator('html').evaluate(e=>e.classList.contains('dark')));
    await page.screenshot({path:path.join(output,'home-dark.png')});
    await page.getByRole('button',{name:'Toggle theme',exact:true}).click();
    await page.goto(base+'what-we-do.html',{waitUntil:'networkidle'});
    await page.waitForFunction(()=>document.documentElement.dataset.servicesReady==='true');
    assert.equal(await page.locator('.replica-service-card').count(),22);
    for(const [group,count]of [['Corporate',4],['Training',4],['Management',5],['Technology',9],['All',22]]){
      await page.locator('[data-filter=services]').filter({hasText:new RegExp('^'+group+'\\s*\\(')}).click();
      assert.equal(await page.locator('.replica-service-card:not([hidden])').count(),count,group);
    }
    await page.getByRole('button',{name:'View details',exact:true}).first().click();
    assert.ok(await page.locator('.replica-service-card').first().locator('li').count()>0);
    await page.getByRole('button',{name:'Show less',exact:true}).click();
    await page.goto(base+'insights.html',{waitUntil:'networkidle'});
    const articles=page.locator('a[data-insight-category]');
    assert.equal(await articles.count(),9);
    await page.locator('[data-filter=insights]').filter({hasText:/^Strategy$/}).click();
    assert.ok(await page.locator('a[data-insight-category]:not([hidden])').count()>0);
    await page.locator('[data-filter=insights]').filter({hasText:/^All$/}).click();
    const articleURL=await articles.first().getAttribute('href');
    await articles.first().click();
    assert.ok(page.url().includes(articleURL));
    await page.goto(base+'contact.html',{waitUntil:'networkidle'});
    await page.evaluate(()=>{window.addEventListener('formatiqs:email-request',e=>{window.__emailRequest=e.detail.url;e.preventDefault();});});
    await page.getByLabel('Full Name *',{exact:true}).fill('Replica Test');
    await page.getByLabel('Email *',{exact:true}).fill('replica-test@example.com');
    await page.getByLabel('Message',{exact:true}).fill('Local test only — no message will be sent.');
    await page.getByRole('button',{name:'Send Message'}).click();
    assert.match(await page.evaluate(()=>window.__emailRequest),/^mailto:coe@formatiqs.in/);
    assert.ok(decodeURIComponent(await page.evaluate(()=>window.__emailRequest)).includes('Local test only'));
    for(const width of [390,320]){
      await page.setViewportSize({width,height:844});
      await page.goto(base,{waitUntil:'networkidle'});
      assert.ok(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth),'Home overflow '+width);
      await page.getByRole('button',{name:'Toggle menu',exact:true}).click();
      assert.ok(await page.locator('#replica-mobile-menu').isVisible());
      await page.keyboard.press('Escape');
      assert.equal(await page.locator('#replica-mobile-menu').isVisible(),false);
    }
    await page.setViewportSize({width:390,height:844});
    await page.screenshot({path:path.join(output,'home-mobile.png')});
    await page.getByRole('button',{name:'Toggle menu',exact:true}).click();
    await page.locator('#replica-mobile-menu').getByRole('link',{name:'About Us',exact:true}).click();
    await page.waitForURL(base+'about.html');
    const files=fs.readdirSync(root,{recursive:true}).filter(f=>f.endsWith('.html'));
    let imageCount=0;
    for(const file of files){
      const response=await page.goto(base+file,{waitUntil:'networkidle'});
      assert.equal(response.status(),200,file);
      await page.evaluate(async()=>{document.querySelectorAll('img').forEach(i=>i.loading='eager');await Promise.all([...document.images].map(i=>i.decode().catch(()=>{})));});
      const broken=await page.locator('img').evaluateAll(imgs=>imgs.filter(i=>!i.complete||i.naturalWidth===0).map(i=>i.src));
      assert.deepEqual(broken,[],file+' broken images');
      imageCount+=await page.locator('img').count();
      assert.ok(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth),file+' mobile overflow');
      const links=await page.locator('a[href]').evaluateAll(as=>as.map(a=>a.getAttribute('href')).filter(h=>!/^https?:|^mailto:|^tel:|^#/.test(h)));
      for(const href of links){const url=new URL(href,base+file);const relative=decodeURIComponent(url.pathname.slice(1));assert.ok(fs.existsSync(path.join(root,relative)),file+' -> '+href);if(url.hash){const check=await context.newPage();await check.goto(url.href,{waitUntil:'domcontentloaded'});assert.ok(await check.locator(`[id="${url.hash.slice(1)}"]`).count(),file+' broken anchor '+href);await check.close();}}
    }
    assert.deepEqual(failed,[],'HTTP resource errors');
    assert.deepEqual(errors,[],'JavaScript errors');
    const result={pages:files.length,renderedImages:imageCount,services:22,insightArticles:9,tests:['light/dark persistence','cookie choices','service filters and expansion','insight filters and navigation','email handoff without sending','mobile menu and Escape','320px/390px layouts','all local links and assets'],errors};
    fs.writeFileSync(path.join(output,'results.json'),JSON.stringify(result,null,2));
    console.log(JSON.stringify(result));
  } finally { if(browser) await browser.close(); await new Promise(resolve=>server.close(resolve)); }
})().catch(e=>{console.error(e);process.exitCode=1;});
