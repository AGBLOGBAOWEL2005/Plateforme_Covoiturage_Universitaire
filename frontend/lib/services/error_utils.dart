import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:http/http.dart' as http;

String extractErrorMessage(http.Response response) {
  try {
    final decoded = jsonDecode(response.body);
    if (decoded is Map<String, dynamic>) {
      final msg = decoded['message'] ?? decoded['error'] ?? decoded['detail'];
      if (msg is String && msg.isNotEmpty) return msg;
    }
    if (decoded is String && decoded.isNotEmpty) return decoded;
  } catch (_) {}
  final plain = response.body.trim();
  if (plain.isNotEmpty && plain.length < 400 && !plain.startsWith('<') && !plain.startsWith('{') && !plain.startsWith('[')) return plain;
  return 'Erreur ${response.statusCode}. Veuillez reessayer.';
}

void logNetworkError(String context, http.Response response) {
  debugPrint('[$context] HTTP ${response.statusCode}');
}

void logSilentError(String context, Object error) {
  debugPrint('[$context] ${error.runtimeType}');
}

void showErrorSnackBar(
  BuildContext context,
  String message, {
  bool isAuthError = false,
}) {
  ScaffoldMessenger.of(context).showSnackBar(
    SnackBar(
      content: Text(message),
      action: isAuthError
          ? SnackBarAction(
              label: 'Se reconnecter',
              onPressed: () => context.go('/login'),
            )
          : null,
    ),
  );
}