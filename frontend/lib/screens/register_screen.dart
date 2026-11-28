import 'package:flutter/cupertino.dart';
import 'package:flutter/material.dart';
import 'package:flutter/gestures.dart';
import 'package:go_router/go_router.dart';

import '../constants/colors.dart';
import '../services/auth_service.dart';
import '../services/error_utils.dart';
import '../widgets/custom_button.dart';
import '../widgets/custom_input.dart';

class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key});

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  final _formKey = GlobalKey<FormState>();
  bool _isLoading = false;

  final _firstName = TextEditingController();
  final _lastName = TextEditingController();
  final _email = TextEditingController();
  final _phone = TextEditingController();
  final _password = TextEditingController();

  Future<void> _handleRegister() async {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _isLoading = true);
    final email = _email.text.trim();
    final result = await AuthService.register({
      'firstName': _firstName.text.trim(),
      'lastName': _lastName.text.trim(),
      'email': email,
      'password': _password.text,
      'phone': _phone.text.trim(),
    });
    if (!mounted) return;
    setState(() => _isLoading = false);

    if (result.success) {
      context.go('/home');
    } else if (result.twoFactorRequired) {
      context.go('/verify-2fa', extra: email);
    } else {
      showErrorSnackBar(
        context,
        result.message ?? "Echec de l'inscription",
        isAuthError: result.isAuthError,
      );
    }
  }

  @override
  void dispose() {
    _firstName.dispose();
    _lastName.dispose();
    _email.dispose();
    _phone.dispose();
    _password.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppColors.background,
      appBar: AppBar(
        title: const Text('Creer un compte'),
        leadingWidth: 64,
        leading: Padding(
          padding: const EdgeInsets.only(left: 16),
          child: IconButton(
            onPressed: () => context.go('/login'),
            icon: const Icon(CupertinoIcons.back, size: 18),
            style: IconButton.styleFrom(
              backgroundColor: AppColors.surface,
              fixedSize: const Size(40, 40),
              shape: const CircleBorder(),
            ),
          ),
        ),
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.fromLTRB(24, 8, 24, 32),
        child: Center(
          child: ConstrainedBox(
            constraints: const BoxConstraints(maxWidth: 560),
            child: Form(
              key: _formKey,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: CustomInput(
                          label: 'Prenom',
                          icon: CupertinoIcons.person_crop_circle,
                          controller: _firstName,
                          validator: (v) => v == null || v.trim().isEmpty ? "Requis" : null,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: CustomInput(
                          label: 'Nom',
                          icon: CupertinoIcons.person,
                          controller: _lastName,
                          validator: (v) => v == null || v.trim().isEmpty ? "Requis" : null,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 16),
                  CustomInput(
                    label: 'Email institutionnel',
                    icon: CupertinoIcons.mail,
                    controller: _email,
                    keyboardType: TextInputType.emailAddress,
                    validator: (v) {
                      if (v == null || v.isEmpty) return 'Requis';
                      if (!v.trim().endsWith('@esmt.sn')) {
                        return 'Utilisez une adresse @esmt.sn';
                      }
                      return null;
                    },
                  ),
                  const SizedBox(height: 16),
                  CustomInput(
                    label: 'Telephone',
                    icon: CupertinoIcons.phone,
                    controller: _phone,
                    keyboardType: TextInputType.phone,
                    validator: (v) => RegExp(r"^(77|76|78|70|75)\d{7}$").hasMatch(v?.trim() ?? "") ? null : "Numéro sénégalais invalide",
                  ),
                  const SizedBox(height: 16),
                  CustomInput(
                    label: 'Mot de passe',
                    icon: CupertinoIcons.lock,
                    controller: _password,
                    obscureText: true,
                    validator: (v) => (v == null || !RegExp(r'^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@#$%^&+=!]).{8,}$').hasMatch(v))
                        ? '8 caractères, majuscule, minuscule, chiffre et caractère spécial requis' : null,
                  ),
                  const SizedBox(height: 16),
                  const Text('Vous pourrez enregistrer un véhicule après la connexion.'),
                  const SizedBox(height: 24),
                  CustomButton(
                    label: "S'inscrire",
                    loading: _isLoading,
                    onPressed: _handleRegister,
                  ),
                  const SizedBox(height: 16),
                  Center(
                    child: RichText(
                      text: TextSpan(
                        style: Theme.of(context).textTheme.bodySmall,
                        children: [
                          const TextSpan(text: 'Deja un compte ? '),
                          TextSpan(
                            text: 'Se connecter',
                            style: TextStyle(
                              color: AppColors.primary,
                              fontWeight: FontWeight.w700,
                            ),
                            recognizer: TapGestureRecognizer()
                              ..onTap = () => context.go('/login'),
                          ),
                        ],
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}

