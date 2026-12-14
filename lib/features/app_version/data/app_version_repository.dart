import 'package:cloud_firestore/cloud_firestore.dart';
import 'package:firebase_core/firebase_core.dart';
import '../models/app_version_config.dart';

class AppVersionRepository {
  final FirebaseFirestore? _db;

  AppVersionRepository({FirebaseFirestore? firestore})
      : _db = firestore ?? (Firebase.apps.isNotEmpty ? FirebaseFirestore.instance : null);

  /// Flux temps réel : si le responsable relève la version minimale,
  /// les clients sont bloqués sans redémarrer l'app.
  Stream<AppVersionConfig> watch() {
    final db = _db;
    if (db == null) {
      return Stream.value(const AppVersionConfig());
    }
    return db.collection('settings').doc('app_version').snapshots().map(
          (snap) => AppVersionConfig.fromMap(snap.data() ?? {}),
        );
  }
}