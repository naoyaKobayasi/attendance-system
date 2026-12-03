// パスキー(WebAuthn)。Spring Security が /login/webauthn.js として配信するスクリプトを利用する。
// ※ setupLogin / setupRegistration の引数仕様は Spring Security のバージョンで変わり得る。README参照。
(function () {
  var token = document.querySelector('meta[name="_csrf"]');
  var header = document.querySelector('meta[name="_csrf_header"]');
  var headers = {};
  if (token && header) { headers[header.content] = token.content; }

  var signin = document.getElementById('passkey-signin');
  if (signin && typeof window.setupLogin === 'function') {
    window.setupLogin(headers, '', signin);
  }
  var reg = document.getElementById('register');
  if (reg && typeof window.setupRegistration === 'function') {
    // この版の webauthn.js は第3引数に「画面要素を返すオブジェクト」を要求する
    var $ = function (id) { return document.getElementById(id); };
    var ui = {
      getRegisterButton: function () { return $('register'); },
      getSuccess: function () { return $('success'); },
      getError: function () { return $('error'); },
      getLabelInput: function () { return $('label'); },
      // 削除はこのアプリ独自のフォーム(/passkey/delete)で行うため、JS側の削除フォームは無し
      getDeleteForms: function () { return []; }
    };
    window.setupRegistration(headers, '', ui);
  }
})();
