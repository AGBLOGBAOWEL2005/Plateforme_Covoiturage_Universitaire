import 'dart:convert';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:covoiturage_esmt/services/auth_service.dart';

String token(int exp) => 'e30.${base64Url.encode(utf8.encode(jsonEncode({'exp': exp})))}.signature';

void main() {
  test('absent or malformed token is rejected', () async {
    SharedPreferences.setMockInitialValues({});
    expect(await AuthService.isLoggedIn(), isFalse);
    SharedPreferences.setMockInitialValues({'jwt': 'invalid'});
    expect(await AuthService.isLoggedIn(), isFalse);
  });
  test('expired token is rejected', () async {
    SharedPreferences.setMockInitialValues({'jwt': token(1)});
    expect(await AuthService.isLoggedIn(), isFalse);
  });
  test('unexpired token allows local navigation', () async {
    final exp = DateTime.now().millisecondsSinceEpoch ~/ 1000 + 600;
    SharedPreferences.setMockInitialValues({'jwt': token(exp)});
    expect(await AuthService.isLoggedIn(), isTrue);
  });
}
