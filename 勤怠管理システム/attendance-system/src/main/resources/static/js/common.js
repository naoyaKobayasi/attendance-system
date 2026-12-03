// CSP(script-src 'self')のためインラインJSは使わず、data属性で確認ダイアログを実現する
document.addEventListener('submit', function (e) {
  var msg = e.target.getAttribute && e.target.getAttribute('data-confirm');
  if (msg && !window.confirm(msg)) { e.preventDefault(); }
});
