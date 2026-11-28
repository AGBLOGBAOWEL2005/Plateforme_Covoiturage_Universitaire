import 'package:flutter_test/flutter_test.dart';
import 'package:covoiturage_esmt/main.dart';
import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';

void main() {
  testWidgets('App starts on login screen', (tester) async {
    SharedPreferences.setMockInitialValues({});
    await tester.pumpWidget(CovoiturageESMTApp(themeOverride: ThemeData()));
    await tester.pumpAndSettle();
    expect(find.text('CovoiturageESMT'), findsOneWidget);
    expect(find.text('Se connecter'), findsOneWidget);
  });
}
