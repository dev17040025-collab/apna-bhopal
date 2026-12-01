/* Apna Bhopal - 3D animations (Three.js r128, global THREE).
   - mount(canvas, "lake"):  home + login hero. Bhopal ki jheel (lehrein), tairte category pins, gumbad-minar skyline.
   - background(canvas):     baaki pages ke peeche halka 3D background (fixed canvas #bg3d).
   - cards(root):            business cards par 3D tilt (mouse) + scroll par aana.
   Performance: ek waqt par sirf ek WebGL scene; tab chhupne / canvas screen se bahar hone par ruk jata hai;
   mobile par kam detail; "reduce motion" par sirf ek static frame; WebGL na ho to 2D fallback (hero) ya kuch nahi (background). */
(function () {
  "use strict";

  var mq = function (q) { return !!(window.matchMedia && window.matchMedia(q).matches); };
  var reduceMotion = mq("(prefers-reduced-motion: reduce)");
  var isMobile = mq("(max-width: 700px)") || /Mobi|Android/i.test(navigator.userAgent);
  var lowEnd = isMobile && (navigator.hardwareConcurrency || 4) <= 4;
  var canHover = mq("(hover: hover) and (pointer: fine)");

  var active = null; // { canvas, variant, isBg, raf, cleanup[] }

  /* ---------------- common helpers ---------------- */

  function stop() {
    if (!active) return;
    var a = active;
    active = null;
    cancelAnimationFrame(a.raf);
    a.cleanup.forEach(function (fn) { try { fn(); } catch (e) {} });
    if (a.isBg) document.body.classList.remove("bg3d-on");
  }

  function newState(canvas, variant, isBg) {
    return { canvas: canvas, variant: variant, isBg: !!isBg, raf: 0, cleanup: [] };
  }

  function disposeScene(scene) {
    scene.traverse(function (o) {
      if (o.geometry) o.geometry.dispose();
      if (o.material) {
        (Array.isArray(o.material) ? o.material : [o.material]).forEach(function (m) {
          if (m.map) m.map.dispose();
          m.dispose();
        });
      }
    });
  }

  function makeRenderer(T, canvas, lowPower) {
    try {
      var r = new T.WebGLRenderer({
        canvas: canvas, alpha: true, antialias: !isMobile,
        powerPreference: lowPower ? "low-power" : "default"
      });
      r.setPixelRatio(Math.min(window.devicePixelRatio || 1, isMobile ? 1.25 : 1.75));
      r.setClearColor(0x000000, 0);
      return r;
    } catch (e) {
      return null;
    }
  }

  /* Animation loop: pauses when the tab is hidden or the canvas is off-screen; optional FPS cap. */
  function run(st, frame, fps) {
    var minDt = fps ? 1000 / fps : 0, last = 0, visible = !document.hidden, onScreen = true, t0 = performance.now();
    st.frame = frame;
    function loop(now) {
      st.raf = requestAnimationFrame(loop);
      if (!document.body.contains(st.canvas)) { if (active === st) stop(); else cancelAnimationFrame(st.raf); return; }
      if (!visible || !onScreen) return;
      if (minDt && now - last < minDt) return;
      last = now;
      frame((now - t0) / 1000);
    }
    function onVis() { visible = !document.hidden; }
    document.addEventListener("visibilitychange", onVis);
    st.cleanup.push(function () { document.removeEventListener("visibilitychange", onVis); });
    if ("IntersectionObserver" in window) {
      var io = new IntersectionObserver(function (es) { onScreen = es[0].isIntersecting; });
      io.observe(st.canvas);
      st.cleanup.push(function () { io.disconnect(); });
    }
    if (reduceMotion) { frame(0); return; } // reduce motion: ek static frame, koi loop nahi
    st.raf = requestAnimationFrame(loop);
  }

  function watchSize(st, fn) {
    fn();
    if ("ResizeObserver" in window) {
      var ro = new ResizeObserver(function () { fn(); if (reduceMotion && st.frame) st.frame(0); });
      ro.observe(st.canvas);
      st.cleanup.push(function () { ro.disconnect(); });
    } else {
      var h = function () { fn(); if (reduceMotion && st.frame) st.frame(0); };
      window.addEventListener("resize", h);
      st.cleanup.push(function () { window.removeEventListener("resize", h); });
    }
  }

  function watchPointer(st) {
    var p = { x: 0, y: 0, moved: false };
    function onMove(e) {
      p.x = (e.clientX / window.innerWidth - 0.5) * 2;
      p.y = (e.clientY / window.innerHeight - 0.5) * 2;
      p.moved = true;
    }
    window.addEventListener("pointermove", onMove, { passive: true });
    st.cleanup.push(function () { window.removeEventListener("pointermove", onMove); });
    return p;
  }

  function canvasTexture(T, size, draw) {
    var c = document.createElement("canvas");
    c.width = c.height = size;
    draw(c.getContext("2d"), size);
    return new T.CanvasTexture(c);
  }

  function emojiTexture(T, emoji, ringColor) {
    return canvasTexture(T, 128, function (x) {
      x.beginPath(); x.arc(64, 64, 58, 0, Math.PI * 2); x.fillStyle = "#ffffff"; x.fill();
      x.lineWidth = 7; x.strokeStyle = ringColor; x.stroke();
      x.font = "62px 'Apple Color Emoji','Segoe UI Emoji','Noto Color Emoji',sans-serif";
      x.textAlign = "center"; x.textBaseline = "middle";
      x.fillText(emoji, 64, 70);
    });
  }

  function glowTexture(T, rgb) {
    return canvasTexture(T, 128, function (x) {
      var g = x.createRadialGradient(64, 64, 0, 64, 64, 64);
      g.addColorStop(0, "rgba(" + rgb + ",1)");
      g.addColorStop(0.25, "rgba(" + rgb + ",.55)");
      g.addColorStop(1, "rgba(" + rgb + ",0)");
      x.fillStyle = g; x.fillRect(0, 0, 128, 128);
    });
  }

  /* ---------------- 1) Bhopal lake hero ---------------- */

  var CATS = [
    ["🍴", 0xf47b20, "#f47b20"], ["🛍️", 0x1257c9, "#1257c9"], ["➕", 0xe11d48, "#e11d48"],
    ["🎓", 0x17a34a, "#17a34a"], ["💄", 0xdb2777, "#db2777"], ["🚗", 0x7c3aed, "#7c3aed"]
  ];

  function lake(T, canvas) {
    var renderer = makeRenderer(T, canvas, false);
    if (!renderer) { fallback(canvas); return; }
    var st = newState(canvas, "lake", false);
    active = st;

    var scene = new T.Scene();
    scene.fog = new T.Fog(0x0a1d44, 12, 34);
    var camera = new T.PerspectiveCamera(48, 1, 0.1, 100);
    camera.position.set(0, 2.6, 10);

    scene.add(new T.HemisphereLight(0xbcd7ff, 0x0a1d44, 0.9));
    var warm = new T.DirectionalLight(0xffc58a, 0.9); warm.position.set(-6, 5, -4); scene.add(warm);
    var key = new T.DirectionalLight(0xffffff, 0.5); key.position.set(4, 6, 8); scene.add(key);

    /* Dhalta suraj (glow) */
    var sun = new T.Sprite(new T.SpriteMaterial({
      map: glowTexture(T, "255,170,90"), transparent: true, depthWrite: false, blending: T.AdditiveBlending
    }));
    sun.scale.set(9, 9, 1); sun.position.set(-4, 2.2, -14); scene.add(sun);

    /* Taare */
    var nStars = isMobile ? 60 : 140, sp = new Float32Array(nStars * 3);
    for (var s = 0; s < nStars; s++) {
      sp[s * 3] = (Math.random() - 0.5) * 40;
      sp[s * 3 + 1] = 2 + Math.random() * 9;
      sp[s * 3 + 2] = -6 - Math.random() * 16;
    }
    var sg = new T.BufferGeometry(); sg.setAttribute("position", new T.BufferAttribute(sp, 3));
    var stars = new T.Points(sg, new T.PointsMaterial({ color: 0xffffff, size: 0.06, transparent: true, opacity: 0.8 }));
    scene.add(stars);

    /* Skyline: purane Bhopal jaisi gumbad + minar silhouette (generic shapes) */
    var sky = new T.Group(), dark = new T.MeshBasicMaterial({ color: 0x0b1f4d });
    function block(w, h, x) { var m = new T.Mesh(new T.BoxGeometry(w, h, 1), dark); m.position.set(x, h / 2, 0); sky.add(m); }
    function dome(r, x, y) {
      var m = new T.Mesh(new T.SphereGeometry(r, 18, 10, 0, Math.PI * 2, 0, Math.PI / 2), dark);
      m.position.set(x, y, 0); sky.add(m);
    }
    function minar(x, h) {
      var c = new T.Mesh(new T.CylinderGeometry(0.12, 0.16, h, 8), dark); c.position.set(x, h / 2, 0); sky.add(c);
      var top = new T.Mesh(new T.SphereGeometry(0.2, 10, 8), dark); top.position.set(x, h + 0.12, 0); sky.add(top);
    }
    block(6, 1.2, 0); dome(1.1, 0, 1.2); dome(0.7, -1.9, 1.2); dome(0.7, 1.9, 1.2); minar(-3.2, 3.4); minar(3.2, 3.4);
    block(3, 0.8, -7.5); dome(0.6, -7.5, 0.8); minar(-9.1, 2.2);
    block(4, 1.0, 7.8); block(1.2, 2.0, 10); dome(0.5, 6.8, 1.0);
    sky.position.set(0, -1.6, -13);
    scene.add(sky);

    /* Jheel: lehron wala paani (flatShading = normals shader mein, CPU par sirf height update) */
    var segX = lowEnd ? 24 : (isMobile ? 32 : 56), segY = Math.round(segX / 2);
    var wgeo = new T.PlaneGeometry(44, 22, segX, segY);
    var wpos = wgeo.attributes.position, base = new Float32Array(wpos.count * 2);
    for (var i = 0; i < wpos.count; i++) { base[i * 2] = wpos.getX(i); base[i * 2 + 1] = wpos.getY(i); }
    var water = new T.Mesh(wgeo, new T.MeshPhongMaterial({
      color: 0x1d5fc4, emissive: 0x0a2a66, specular: 0x9fd0ff, shininess: 90,
      flatShading: true, transparent: true, opacity: 0.96
    }));
    water.rotation.x = -Math.PI / 2; water.position.set(0, -1.6, -4);
    scene.add(water);

    /* Category pins jo jheel ke upar tairte hain, neeche lehron ke ring */
    var pins = [], count = isMobile ? 4 : 6;
    for (var k = 0; k < count; k++) {
      var c = CATS[k], g = new T.Group();
      var mat = new T.MeshStandardMaterial({ color: c[1], metalness: 0.3, roughness: 0.35 });
      var head = new T.Mesh(new T.SphereGeometry(0.55, 24, 20), mat);
      var tip = new T.Mesh(new T.ConeGeometry(0.43, 0.95, 24), mat); tip.rotation.x = Math.PI; tip.position.y = -0.7;
      var icon = new T.Sprite(new T.SpriteMaterial({ map: emojiTexture(T, c[0], c[2]), transparent: true }));
      icon.scale.set(0.8, 0.8, 1); icon.position.set(0, 0.02, 0.62);
      g.add(head, tip, icon);
      var ripple = new T.Mesh(new T.RingGeometry(0.35, 0.43, 40),
        new T.MeshBasicMaterial({ color: 0xffffff, transparent: true, opacity: 0.5, side: T.DoubleSide, depthWrite: false }));
      ripple.rotation.x = -Math.PI / 2;
      scene.add(g); scene.add(ripple);
      pins.push({ g: g, ripple: ripple, phase: k * 1.1, x: 0, y: 0.5, z: 0 });
    }

    var lookX = 1.5;
    watchSize(st, function () {
      var w = canvas.clientWidth || 300, h = canvas.clientHeight || 200, narrow = w < 700;
      renderer.setSize(w, h, false);
      camera.aspect = w / h;
      camera.fov = narrow ? 58 : 48;
      camera.updateProjectionMatrix();
      lookX = narrow ? 1.2 : 2.2;
      pins.forEach(function (p, i) {
        if (narrow) {
          p.x = 0.4 + (i % 2) * 2.2; p.z = -0.6 - Math.floor(i / 2) * 2.6; p.y = 0.9 + (i % 2) * 0.4;
        } else {
          var a = pins.length > 1 ? i / (pins.length - 1) : 0;
          p.x = 1.0 + a * 6.4; p.z = -0.8 - Math.sin(a * Math.PI) * 2.8; p.y = 0.45 + (i % 2) * 0.35;
        }
      });
    });

    var ptr = watchPointer(st);
    st.cleanup.push(function () { disposeScene(scene); renderer.dispose(); });

    run(st, function (t) {
      for (var i = 0; i < wpos.count; i++) {
        var x = base[i * 2], y = base[i * 2 + 1];
        wpos.setZ(i, Math.sin(x * 0.45 + t * 1.2) * 0.16 + Math.cos(y * 0.6 + t * 0.9) * 0.12 + Math.sin((x + y) * 0.25 + t * 0.6) * 0.08);
      }
      wpos.needsUpdate = true;

      pins.forEach(function (p) {
        p.g.position.set(p.x, p.y + Math.sin(t * 1.4 + p.phase) * 0.25, p.z);
        p.g.rotation.y = Math.sin(t * 0.8 + p.phase) * 0.35;
        p.g.rotation.z = Math.sin(t * 1.1 + p.phase) * 0.05;
        var cyc = (t * 0.5 + p.phase * 0.3) % 1;
        p.ripple.position.set(p.x, -1.48, p.z);
        p.ripple.scale.setScalar(1 + cyc * 3);
        p.ripple.material.opacity = 0.55 * (1 - cyc);
      });

      sun.material.opacity = 0.85 + Math.sin(t * 0.5) * 0.1;
      stars.rotation.y = t * 0.01;

      var sway = ptr.moved ? 0 : Math.sin(t * 0.25) * 0.5; // touch screens: halka apne-aap hilna
      camera.position.x += (ptr.x * 0.8 + sway - camera.position.x) * 0.05;
      camera.position.y += (2.6 - ptr.y * 0.4 - camera.position.y) * 0.05;
      camera.lookAt(lookX, 0.2, -3);
      renderer.render(scene, camera);
    }, lowEnd ? 30 : 0);
  }

  /* ---------------- 2) Ambient background (other pages) ---------------- */

  function ambient(T, canvas) {
    var renderer = makeRenderer(T, canvas, true);
    if (!renderer) return; // background optional hai: WebGL na ho to kuch nahi
    var st = newState(canvas, "ambient", true);
    active = st;
    document.body.classList.add("bg3d-on");

    var scene = new T.Scene();
    var camera = new T.PerspectiveCamera(50, 1, 0.1, 100);
    camera.position.set(0, 0, 12);
    scene.add(new T.AmbientLight(0xffffff, 0.8));
    var dl = new T.DirectionalLight(0xffffff, 0.6); dl.position.set(3, 5, 8); scene.add(dl);

    var colors = [0x1257c9, 0xf47b20, 0x17a34a, 0x7c3aed];
    var makers = [
      function () { return new T.IcosahedronGeometry(0.9, 0); },
      function () { return new T.OctahedronGeometry(0.8, 0); },
      function () { return new T.TorusGeometry(0.7, 0.22, 10, 24); },
      function () { return new T.ConeGeometry(0.6, 1.2, 5); }
    ];
    var shapes = [], n = isMobile ? 6 : 11;
    for (var i = 0; i < n; i++) {
      var side = i % 2 === 0 ? -1 : 1;
      var m = new T.Mesh(makers[i % makers.length](), new T.MeshStandardMaterial({
        color: colors[i % colors.length], flatShading: true, roughness: 0.5,
        transparent: true, opacity: 0.14 + Math.random() * 0.12
      }));
      m.userData = {
        side: side, off: Math.random(), y: (Math.random() - 0.5) * 12, z: -4 + Math.random() * 5,
        s: 0.3 + Math.random() * 0.7, p: Math.random() * 6.28
      };
      m.scale.setScalar(0.6 + Math.random() * 0.9);
      shapes.push(m); scene.add(m);
    }

    var spread = 6;
    watchSize(st, function () {
      var w = canvas.clientWidth || 300, h = canvas.clientHeight || 200;
      renderer.setSize(w, h, false);
      camera.aspect = w / h; camera.updateProjectionMatrix();
      spread = w < 700 ? 2.6 : 6.2; // content ke beech nahi, kinaron par
    });

    var ptr = watchPointer(st);
    st.cleanup.push(function () { disposeScene(scene); renderer.dispose(); });

    run(st, function (t) {
      var scroll = Math.min(window.scrollY || 0, 4000) * 0.0012;
      shapes.forEach(function (m) {
        var u = m.userData;
        m.position.x = u.side * (spread + u.off * 2.2);
        m.position.y = u.y + Math.sin(t * u.s + u.p) * 0.4 + scroll * (0.5 + u.off);
        m.position.z = u.z;
        m.rotation.x = t * 0.2 * u.s + u.p;
        m.rotation.y = t * 0.3 * u.s;
      });
      camera.position.x += (ptr.x * 0.5 - camera.position.x) * 0.04;
      camera.position.y += (-ptr.y * 0.3 - camera.position.y) * 0.04;
      camera.lookAt(0, 0, 0);
      renderer.render(scene, camera);
    }, 30); // background ke liye 30 FPS kaafi hai (battery bachti hai)
  }

  /* ---------------- 3) 2D fallback (no WebGL / Three.js not loaded) ---------------- */

  function fallback(canvas) {
    var ctx = canvas.getContext("2d");
    if (!ctx) return;
    var st = newState(canvas, "lake", false);
    active = st;
    var P = [], w = 0, h = 0, ptr = watchPointer(st);
    for (var i = 0; i < 50; i++) {
      P.push({ x: Math.random(), y: Math.random(), s: 0.02 + Math.random() * 0.05, r: 1 + Math.random() * 2.5,
        c: ["#f47b20", "#ffffff", "#5b9bff", "#4ade80"][i % 4] });
    }
    watchSize(st, function () { w = canvas.width = canvas.clientWidth || 300; h = canvas.height = canvas.clientHeight || 200; });

    function pin(cx, cy, k, sc) {
      ctx.save(); ctx.translate(cx, cy); ctx.scale(Math.cos(k) * sc, sc);
      ctx.beginPath(); ctx.moveTo(0, 70);
      ctx.bezierCurveTo(-60, 10, -52, -62, 0, -62); ctx.bezierCurveTo(52, -62, 60, 10, 0, 70);
      var g = ctx.createLinearGradient(-50, -60, 50, 70); g.addColorStop(0, "#ffb066"); g.addColorStop(1, "#e2620c");
      ctx.fillStyle = g; ctx.shadowColor = "rgba(244,123,32,.6)"; ctx.shadowBlur = 30; ctx.fill(); ctx.shadowBlur = 0;
      ctx.beginPath(); ctx.arc(0, -14, 20, 0, 6.3); ctx.fillStyle = "#fff"; ctx.fill(); ctx.restore();
    }

    run(st, function (t) {
      ctx.clearRect(0, 0, w, h);
      /* jheel ki lehrein */
      ctx.strokeStyle = "rgba(160,200,255,.35)"; ctx.lineWidth = 2;
      for (var r = 0; r < 4; r++) {
        ctx.beginPath();
        for (var x = 0; x <= w; x += 12) {
          var y = h * (0.78 + r * 0.06) + Math.sin(x * 0.02 + t * 1.5 + r) * 4;
          if (x === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
        }
        ctx.stroke();
      }
      P.forEach(function (p) {
        p.y -= p.s * 0.004; if (p.y < -0.05) p.y = 1.05;
        ctx.globalAlpha = 0.75; ctx.fillStyle = p.c;
        ctx.beginPath(); ctx.arc(p.x * w + Math.sin(t + p.x * 9) * 10, p.y * h * 0.7, p.r, 0, 6.3); ctx.fill();
      });
      ctx.globalAlpha = 1;
      var cx = w < 700 ? w * 0.78 : w * 0.72, cy = h * 0.42 + Math.sin(t * 1.6) * 12, sc = w < 700 ? 0.7 : 1.2;
      pin(cx + ptr.x * 12, cy, t * 1.1, sc);
    }, 30);
  }

  /* ---------------- public API ---------------- */

  function mount(canvas, variant) {
    if (!canvas) return;
    variant = variant || "lake";
    if (active && active.canvas === canvas && active.variant === variant) return;
    stop();
    var T = window.THREE;
    if (variant === "ambient") { if (T) ambient(T, canvas); return; }
    if (T) lake(T, canvas); else fallback(canvas);
  }

  /* Fixed background for inner pages. Keeps running while the user moves between inner pages. */
  function background(canvas) {
    if (!canvas || (active && active.isBg)) return;
    if (reduceMotion) return; // reduce motion: background ki zaroorat nahi
    stop();
    // fresh canvas each time, so a disposed WebGL context is never reused
    var fresh = canvas.cloneNode(false);
    canvas.parentNode.replaceChild(fresh, canvas);
    mount(fresh, "ambient");
  }

  function stopBackground() {
    if (active && active.isBg) stop();
  }

  /* 3D tilt (mouse) + reveal on scroll for cards */
  var revealIO = ("IntersectionObserver" in window && !reduceMotion)
    ? new IntersectionObserver(function (es) {
        es.forEach(function (e) {
          if (!e.isIntersecting) return;
          var el = e.target;
          el.classList.add("fx-in");
          revealIO.unobserve(el);
          setTimeout(function () { el.style.transitionDelay = ""; }, 900);
        });
      }, { rootMargin: "0px 0px -30px 0px" })
    : null;

  function cards(root) {
    if (!root || reduceMotion) return;
    var list = root.querySelectorAll(".biz-card, .my-card, .cat-item");
    Array.prototype.forEach.call(list, function (el, i) {
      if (el.__fx) return;
      el.__fx = true;
      el.style.animation = "none"; // purana CSS fadeUp band, warna wo transform ko override karta hai
      if (revealIO) {
        el.classList.add("fx-reveal");
        el.style.transitionDelay = (i % 6) * 60 + "ms";
        revealIO.observe(el);
      }
      if (canHover) {
        el.classList.add("fx-tilt");
        el.addEventListener("pointermove", function (e) {
          var r = el.getBoundingClientRect();
          var px = (e.clientX - r.left) / r.width - 0.5, py = (e.clientY - r.top) / r.height - 0.5;
          el.style.transform = "perspective(900px) rotateX(" + (-py * 7).toFixed(2) + "deg) rotateY(" + (px * 9).toFixed(2) + "deg) translateY(-4px)";
          el.style.setProperty("--gx", ((px + 0.5) * 100).toFixed(1) + "%");
          el.style.setProperty("--gy", ((py + 0.5) * 100).toFixed(1) + "%");
        });
        el.addEventListener("pointerleave", function () { el.style.transform = ""; });
      }
    });
  }

  window.ABScene = { mount: mount, stop: stop, background: background, stopBackground: stopBackground, cards: cards };
})();
