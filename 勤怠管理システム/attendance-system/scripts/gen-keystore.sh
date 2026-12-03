#!/bin/sh
# 開発用の自己署名証明書を作成(パスキーをlocalhost以外で使う場合のHTTPS用)
keytool -genkeypair -alias attendance -keyalg RSA -keysize 2048 -validity 365 \
  -storetype PKCS12 -keystore keystore.p12 -storepass "${KEYSTORE_PASSWORD:-changeit}" \
  -dname "CN=localhost" -ext "SAN=dns:localhost,ip:127.0.0.1"
