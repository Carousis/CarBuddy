// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'app_database.dart';

// ignore_for_file: type=lint
class $VehiclesTable extends Vehicles with TableInfo<$VehiclesTable, Vehicle> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $VehiclesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _brandMeta = const VerificationMeta('brand');
  @override
  late final GeneratedColumn<String> brand = GeneratedColumn<String>(
    'brand',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _modelMeta = const VerificationMeta('model');
  @override
  late final GeneratedColumn<String> model = GeneratedColumn<String>(
    'model',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _yearMeta = const VerificationMeta('year');
  @override
  late final GeneratedColumn<int> year = GeneratedColumn<int>(
    'year',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _nicknameMeta = const VerificationMeta(
    'nickname',
  );
  @override
  late final GeneratedColumn<String> nickname = GeneratedColumn<String>(
    'nickname',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _plateMeta = const VerificationMeta('plate');
  @override
  late final GeneratedColumn<String> plate = GeneratedColumn<String>(
    'plate',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _transmissionMeta = const VerificationMeta(
    'transmission',
  );
  @override
  late final GeneratedColumn<String> transmission = GeneratedColumn<String>(
    'transmission',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _engineCapacityMeta = const VerificationMeta(
    'engineCapacity',
  );
  @override
  late final GeneratedColumn<int> engineCapacity = GeneratedColumn<int>(
    'engine_capacity',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _fuelTypeMeta = const VerificationMeta(
    'fuelType',
  );
  @override
  late final GeneratedColumn<String> fuelType = GeneratedColumn<String>(
    'fuel_type',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _photoPathMeta = const VerificationMeta(
    'photoPath',
  );
  @override
  late final GeneratedColumn<String> photoPath = GeneratedColumn<String>(
    'photo_path',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _purchaseDateMeta = const VerificationMeta(
    'purchaseDate',
  );
  @override
  late final GeneratedColumn<String> purchaseDate = GeneratedColumn<String>(
    'purchase_date',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _purchasePriceMeta = const VerificationMeta(
    'purchasePrice',
  );
  @override
  late final GeneratedColumn<int> purchasePrice = GeneratedColumn<int>(
    'purchase_price',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _archivedAtMeta = const VerificationMeta(
    'archivedAt',
  );
  @override
  late final GeneratedColumn<DateTime> archivedAt = GeneratedColumn<DateTime>(
    'archived_at',
    aliasedName,
    true,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    brand,
    model,
    year,
    nickname,
    plate,
    transmission,
    engineCapacity,
    fuelType,
    photoPath,
    purchaseDate,
    purchasePrice,
    archivedAt,
    createdAt,
    updatedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'vehicles';
  @override
  VerificationContext validateIntegrity(
    Insertable<Vehicle> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('brand')) {
      context.handle(
        _brandMeta,
        brand.isAcceptableOrUnknown(data['brand']!, _brandMeta),
      );
    } else if (isInserting) {
      context.missing(_brandMeta);
    }
    if (data.containsKey('model')) {
      context.handle(
        _modelMeta,
        model.isAcceptableOrUnknown(data['model']!, _modelMeta),
      );
    } else if (isInserting) {
      context.missing(_modelMeta);
    }
    if (data.containsKey('year')) {
      context.handle(
        _yearMeta,
        year.isAcceptableOrUnknown(data['year']!, _yearMeta),
      );
    } else if (isInserting) {
      context.missing(_yearMeta);
    }
    if (data.containsKey('nickname')) {
      context.handle(
        _nicknameMeta,
        nickname.isAcceptableOrUnknown(data['nickname']!, _nicknameMeta),
      );
    }
    if (data.containsKey('plate')) {
      context.handle(
        _plateMeta,
        plate.isAcceptableOrUnknown(data['plate']!, _plateMeta),
      );
    }
    if (data.containsKey('transmission')) {
      context.handle(
        _transmissionMeta,
        transmission.isAcceptableOrUnknown(
          data['transmission']!,
          _transmissionMeta,
        ),
      );
    }
    if (data.containsKey('engine_capacity')) {
      context.handle(
        _engineCapacityMeta,
        engineCapacity.isAcceptableOrUnknown(
          data['engine_capacity']!,
          _engineCapacityMeta,
        ),
      );
    }
    if (data.containsKey('fuel_type')) {
      context.handle(
        _fuelTypeMeta,
        fuelType.isAcceptableOrUnknown(data['fuel_type']!, _fuelTypeMeta),
      );
    }
    if (data.containsKey('photo_path')) {
      context.handle(
        _photoPathMeta,
        photoPath.isAcceptableOrUnknown(data['photo_path']!, _photoPathMeta),
      );
    }
    if (data.containsKey('purchase_date')) {
      context.handle(
        _purchaseDateMeta,
        purchaseDate.isAcceptableOrUnknown(
          data['purchase_date']!,
          _purchaseDateMeta,
        ),
      );
    }
    if (data.containsKey('purchase_price')) {
      context.handle(
        _purchasePriceMeta,
        purchasePrice.isAcceptableOrUnknown(
          data['purchase_price']!,
          _purchasePriceMeta,
        ),
      );
    }
    if (data.containsKey('archived_at')) {
      context.handle(
        _archivedAtMeta,
        archivedAt.isAcceptableOrUnknown(data['archived_at']!, _archivedAtMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  Vehicle map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return Vehicle(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      brand: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}brand'],
      )!,
      model: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}model'],
      )!,
      year: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}year'],
      )!,
      nickname: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}nickname'],
      ),
      plate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}plate'],
      ),
      transmission: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}transmission'],
      ),
      engineCapacity: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}engine_capacity'],
      ),
      fuelType: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}fuel_type'],
      ),
      photoPath: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}photo_path'],
      ),
      purchaseDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}purchase_date'],
      ),
      purchasePrice: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}purchase_price'],
      ),
      archivedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}archived_at'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
    );
  }

  @override
  $VehiclesTable createAlias(String alias) {
    return $VehiclesTable(attachedDatabase, alias);
  }
}

class Vehicle extends DataClass implements Insertable<Vehicle> {
  final String id;
  final String brand;
  final String model;
  final int year;
  final String? nickname;
  final String? plate;
  final String? transmission;
  final int? engineCapacity;
  final String? fuelType;
  final String? photoPath;
  final String? purchaseDate;
  final int? purchasePrice;
  final DateTime? archivedAt;
  final DateTime createdAt;
  final DateTime updatedAt;
  const Vehicle({
    required this.id,
    required this.brand,
    required this.model,
    required this.year,
    this.nickname,
    this.plate,
    this.transmission,
    this.engineCapacity,
    this.fuelType,
    this.photoPath,
    this.purchaseDate,
    this.purchasePrice,
    this.archivedAt,
    required this.createdAt,
    required this.updatedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['brand'] = Variable<String>(brand);
    map['model'] = Variable<String>(model);
    map['year'] = Variable<int>(year);
    if (!nullToAbsent || nickname != null) {
      map['nickname'] = Variable<String>(nickname);
    }
    if (!nullToAbsent || plate != null) {
      map['plate'] = Variable<String>(plate);
    }
    if (!nullToAbsent || transmission != null) {
      map['transmission'] = Variable<String>(transmission);
    }
    if (!nullToAbsent || engineCapacity != null) {
      map['engine_capacity'] = Variable<int>(engineCapacity);
    }
    if (!nullToAbsent || fuelType != null) {
      map['fuel_type'] = Variable<String>(fuelType);
    }
    if (!nullToAbsent || photoPath != null) {
      map['photo_path'] = Variable<String>(photoPath);
    }
    if (!nullToAbsent || purchaseDate != null) {
      map['purchase_date'] = Variable<String>(purchaseDate);
    }
    if (!nullToAbsent || purchasePrice != null) {
      map['purchase_price'] = Variable<int>(purchasePrice);
    }
    if (!nullToAbsent || archivedAt != null) {
      map['archived_at'] = Variable<DateTime>(archivedAt);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    return map;
  }

  VehiclesCompanion toCompanion(bool nullToAbsent) {
    return VehiclesCompanion(
      id: Value(id),
      brand: Value(brand),
      model: Value(model),
      year: Value(year),
      nickname: nickname == null && nullToAbsent
          ? const Value.absent()
          : Value(nickname),
      plate: plate == null && nullToAbsent
          ? const Value.absent()
          : Value(plate),
      transmission: transmission == null && nullToAbsent
          ? const Value.absent()
          : Value(transmission),
      engineCapacity: engineCapacity == null && nullToAbsent
          ? const Value.absent()
          : Value(engineCapacity),
      fuelType: fuelType == null && nullToAbsent
          ? const Value.absent()
          : Value(fuelType),
      photoPath: photoPath == null && nullToAbsent
          ? const Value.absent()
          : Value(photoPath),
      purchaseDate: purchaseDate == null && nullToAbsent
          ? const Value.absent()
          : Value(purchaseDate),
      purchasePrice: purchasePrice == null && nullToAbsent
          ? const Value.absent()
          : Value(purchasePrice),
      archivedAt: archivedAt == null && nullToAbsent
          ? const Value.absent()
          : Value(archivedAt),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
    );
  }

  factory Vehicle.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return Vehicle(
      id: serializer.fromJson<String>(json['id']),
      brand: serializer.fromJson<String>(json['brand']),
      model: serializer.fromJson<String>(json['model']),
      year: serializer.fromJson<int>(json['year']),
      nickname: serializer.fromJson<String?>(json['nickname']),
      plate: serializer.fromJson<String?>(json['plate']),
      transmission: serializer.fromJson<String?>(json['transmission']),
      engineCapacity: serializer.fromJson<int?>(json['engineCapacity']),
      fuelType: serializer.fromJson<String?>(json['fuelType']),
      photoPath: serializer.fromJson<String?>(json['photoPath']),
      purchaseDate: serializer.fromJson<String?>(json['purchaseDate']),
      purchasePrice: serializer.fromJson<int?>(json['purchasePrice']),
      archivedAt: serializer.fromJson<DateTime?>(json['archivedAt']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'brand': serializer.toJson<String>(brand),
      'model': serializer.toJson<String>(model),
      'year': serializer.toJson<int>(year),
      'nickname': serializer.toJson<String?>(nickname),
      'plate': serializer.toJson<String?>(plate),
      'transmission': serializer.toJson<String?>(transmission),
      'engineCapacity': serializer.toJson<int?>(engineCapacity),
      'fuelType': serializer.toJson<String?>(fuelType),
      'photoPath': serializer.toJson<String?>(photoPath),
      'purchaseDate': serializer.toJson<String?>(purchaseDate),
      'purchasePrice': serializer.toJson<int?>(purchasePrice),
      'archivedAt': serializer.toJson<DateTime?>(archivedAt),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
    };
  }

  Vehicle copyWith({
    String? id,
    String? brand,
    String? model,
    int? year,
    Value<String?> nickname = const Value.absent(),
    Value<String?> plate = const Value.absent(),
    Value<String?> transmission = const Value.absent(),
    Value<int?> engineCapacity = const Value.absent(),
    Value<String?> fuelType = const Value.absent(),
    Value<String?> photoPath = const Value.absent(),
    Value<String?> purchaseDate = const Value.absent(),
    Value<int?> purchasePrice = const Value.absent(),
    Value<DateTime?> archivedAt = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
  }) => Vehicle(
    id: id ?? this.id,
    brand: brand ?? this.brand,
    model: model ?? this.model,
    year: year ?? this.year,
    nickname: nickname.present ? nickname.value : this.nickname,
    plate: plate.present ? plate.value : this.plate,
    transmission: transmission.present ? transmission.value : this.transmission,
    engineCapacity: engineCapacity.present
        ? engineCapacity.value
        : this.engineCapacity,
    fuelType: fuelType.present ? fuelType.value : this.fuelType,
    photoPath: photoPath.present ? photoPath.value : this.photoPath,
    purchaseDate: purchaseDate.present ? purchaseDate.value : this.purchaseDate,
    purchasePrice: purchasePrice.present
        ? purchasePrice.value
        : this.purchasePrice,
    archivedAt: archivedAt.present ? archivedAt.value : this.archivedAt,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
  );
  Vehicle copyWithCompanion(VehiclesCompanion data) {
    return Vehicle(
      id: data.id.present ? data.id.value : this.id,
      brand: data.brand.present ? data.brand.value : this.brand,
      model: data.model.present ? data.model.value : this.model,
      year: data.year.present ? data.year.value : this.year,
      nickname: data.nickname.present ? data.nickname.value : this.nickname,
      plate: data.plate.present ? data.plate.value : this.plate,
      transmission: data.transmission.present
          ? data.transmission.value
          : this.transmission,
      engineCapacity: data.engineCapacity.present
          ? data.engineCapacity.value
          : this.engineCapacity,
      fuelType: data.fuelType.present ? data.fuelType.value : this.fuelType,
      photoPath: data.photoPath.present ? data.photoPath.value : this.photoPath,
      purchaseDate: data.purchaseDate.present
          ? data.purchaseDate.value
          : this.purchaseDate,
      purchasePrice: data.purchasePrice.present
          ? data.purchasePrice.value
          : this.purchasePrice,
      archivedAt: data.archivedAt.present
          ? data.archivedAt.value
          : this.archivedAt,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('Vehicle(')
          ..write('id: $id, ')
          ..write('brand: $brand, ')
          ..write('model: $model, ')
          ..write('year: $year, ')
          ..write('nickname: $nickname, ')
          ..write('plate: $plate, ')
          ..write('transmission: $transmission, ')
          ..write('engineCapacity: $engineCapacity, ')
          ..write('fuelType: $fuelType, ')
          ..write('photoPath: $photoPath, ')
          ..write('purchaseDate: $purchaseDate, ')
          ..write('purchasePrice: $purchasePrice, ')
          ..write('archivedAt: $archivedAt, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    brand,
    model,
    year,
    nickname,
    plate,
    transmission,
    engineCapacity,
    fuelType,
    photoPath,
    purchaseDate,
    purchasePrice,
    archivedAt,
    createdAt,
    updatedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is Vehicle &&
          other.id == this.id &&
          other.brand == this.brand &&
          other.model == this.model &&
          other.year == this.year &&
          other.nickname == this.nickname &&
          other.plate == this.plate &&
          other.transmission == this.transmission &&
          other.engineCapacity == this.engineCapacity &&
          other.fuelType == this.fuelType &&
          other.photoPath == this.photoPath &&
          other.purchaseDate == this.purchaseDate &&
          other.purchasePrice == this.purchasePrice &&
          other.archivedAt == this.archivedAt &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt);
}

class VehiclesCompanion extends UpdateCompanion<Vehicle> {
  final Value<String> id;
  final Value<String> brand;
  final Value<String> model;
  final Value<int> year;
  final Value<String?> nickname;
  final Value<String?> plate;
  final Value<String?> transmission;
  final Value<int?> engineCapacity;
  final Value<String?> fuelType;
  final Value<String?> photoPath;
  final Value<String?> purchaseDate;
  final Value<int?> purchasePrice;
  final Value<DateTime?> archivedAt;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<int> rowid;
  const VehiclesCompanion({
    this.id = const Value.absent(),
    this.brand = const Value.absent(),
    this.model = const Value.absent(),
    this.year = const Value.absent(),
    this.nickname = const Value.absent(),
    this.plate = const Value.absent(),
    this.transmission = const Value.absent(),
    this.engineCapacity = const Value.absent(),
    this.fuelType = const Value.absent(),
    this.photoPath = const Value.absent(),
    this.purchaseDate = const Value.absent(),
    this.purchasePrice = const Value.absent(),
    this.archivedAt = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  VehiclesCompanion.insert({
    required String id,
    required String brand,
    required String model,
    required int year,
    this.nickname = const Value.absent(),
    this.plate = const Value.absent(),
    this.transmission = const Value.absent(),
    this.engineCapacity = const Value.absent(),
    this.fuelType = const Value.absent(),
    this.photoPath = const Value.absent(),
    this.purchaseDate = const Value.absent(),
    this.purchasePrice = const Value.absent(),
    this.archivedAt = const Value.absent(),
    required DateTime createdAt,
    required DateTime updatedAt,
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       brand = Value(brand),
       model = Value(model),
       year = Value(year),
       createdAt = Value(createdAt),
       updatedAt = Value(updatedAt);
  static Insertable<Vehicle> custom({
    Expression<String>? id,
    Expression<String>? brand,
    Expression<String>? model,
    Expression<int>? year,
    Expression<String>? nickname,
    Expression<String>? plate,
    Expression<String>? transmission,
    Expression<int>? engineCapacity,
    Expression<String>? fuelType,
    Expression<String>? photoPath,
    Expression<String>? purchaseDate,
    Expression<int>? purchasePrice,
    Expression<DateTime>? archivedAt,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (brand != null) 'brand': brand,
      if (model != null) 'model': model,
      if (year != null) 'year': year,
      if (nickname != null) 'nickname': nickname,
      if (plate != null) 'plate': plate,
      if (transmission != null) 'transmission': transmission,
      if (engineCapacity != null) 'engine_capacity': engineCapacity,
      if (fuelType != null) 'fuel_type': fuelType,
      if (photoPath != null) 'photo_path': photoPath,
      if (purchaseDate != null) 'purchase_date': purchaseDate,
      if (purchasePrice != null) 'purchase_price': purchasePrice,
      if (archivedAt != null) 'archived_at': archivedAt,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  VehiclesCompanion copyWith({
    Value<String>? id,
    Value<String>? brand,
    Value<String>? model,
    Value<int>? year,
    Value<String?>? nickname,
    Value<String?>? plate,
    Value<String?>? transmission,
    Value<int?>? engineCapacity,
    Value<String?>? fuelType,
    Value<String?>? photoPath,
    Value<String?>? purchaseDate,
    Value<int?>? purchasePrice,
    Value<DateTime?>? archivedAt,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<int>? rowid,
  }) {
    return VehiclesCompanion(
      id: id ?? this.id,
      brand: brand ?? this.brand,
      model: model ?? this.model,
      year: year ?? this.year,
      nickname: nickname ?? this.nickname,
      plate: plate ?? this.plate,
      transmission: transmission ?? this.transmission,
      engineCapacity: engineCapacity ?? this.engineCapacity,
      fuelType: fuelType ?? this.fuelType,
      photoPath: photoPath ?? this.photoPath,
      purchaseDate: purchaseDate ?? this.purchaseDate,
      purchasePrice: purchasePrice ?? this.purchasePrice,
      archivedAt: archivedAt ?? this.archivedAt,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (brand.present) {
      map['brand'] = Variable<String>(brand.value);
    }
    if (model.present) {
      map['model'] = Variable<String>(model.value);
    }
    if (year.present) {
      map['year'] = Variable<int>(year.value);
    }
    if (nickname.present) {
      map['nickname'] = Variable<String>(nickname.value);
    }
    if (plate.present) {
      map['plate'] = Variable<String>(plate.value);
    }
    if (transmission.present) {
      map['transmission'] = Variable<String>(transmission.value);
    }
    if (engineCapacity.present) {
      map['engine_capacity'] = Variable<int>(engineCapacity.value);
    }
    if (fuelType.present) {
      map['fuel_type'] = Variable<String>(fuelType.value);
    }
    if (photoPath.present) {
      map['photo_path'] = Variable<String>(photoPath.value);
    }
    if (purchaseDate.present) {
      map['purchase_date'] = Variable<String>(purchaseDate.value);
    }
    if (purchasePrice.present) {
      map['purchase_price'] = Variable<int>(purchasePrice.value);
    }
    if (archivedAt.present) {
      map['archived_at'] = Variable<DateTime>(archivedAt.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('VehiclesCompanion(')
          ..write('id: $id, ')
          ..write('brand: $brand, ')
          ..write('model: $model, ')
          ..write('year: $year, ')
          ..write('nickname: $nickname, ')
          ..write('plate: $plate, ')
          ..write('transmission: $transmission, ')
          ..write('engineCapacity: $engineCapacity, ')
          ..write('fuelType: $fuelType, ')
          ..write('photoPath: $photoPath, ')
          ..write('purchaseDate: $purchaseDate, ')
          ..write('purchasePrice: $purchasePrice, ')
          ..write('archivedAt: $archivedAt, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $OdometerReadingsTable extends OdometerReadings
    with TableInfo<$OdometerReadingsTable, OdometerReading> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $OdometerReadingsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _vehicleIdMeta = const VerificationMeta(
    'vehicleId',
  );
  @override
  late final GeneratedColumn<String> vehicleId = GeneratedColumn<String>(
    'vehicle_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES vehicles (id)',
    ),
  );
  static const VerificationMeta _readingKmMeta = const VerificationMeta(
    'readingKm',
  );
  @override
  late final GeneratedColumn<int> readingKm = GeneratedColumn<int>(
    'reading_km',
    aliasedName,
    false,
    check: () => ComparableExpr(readingKm).isBiggerOrEqualValue(0),
    type: DriftSqlType.int,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _readingDateMeta = const VerificationMeta(
    'readingDate',
  );
  @override
  late final GeneratedColumn<String> readingDate = GeneratedColumn<String>(
    'reading_date',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _sequenceMeta = const VerificationMeta(
    'sequence',
  );
  @override
  late final GeneratedColumn<int> sequence = GeneratedColumn<int>(
    'sequence',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _sourceMeta = const VerificationMeta('source');
  @override
  late final GeneratedColumn<String> source = GeneratedColumn<String>(
    'source',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('manual'),
  );
  static const VerificationMeta _notesMeta = const VerificationMeta('notes');
  @override
  late final GeneratedColumn<String> notes = GeneratedColumn<String>(
    'notes',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    vehicleId,
    readingKm,
    readingDate,
    sequence,
    source,
    notes,
    createdAt,
    updatedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'odometer_readings';
  @override
  VerificationContext validateIntegrity(
    Insertable<OdometerReading> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('vehicle_id')) {
      context.handle(
        _vehicleIdMeta,
        vehicleId.isAcceptableOrUnknown(data['vehicle_id']!, _vehicleIdMeta),
      );
    } else if (isInserting) {
      context.missing(_vehicleIdMeta);
    }
    if (data.containsKey('reading_km')) {
      context.handle(
        _readingKmMeta,
        readingKm.isAcceptableOrUnknown(data['reading_km']!, _readingKmMeta),
      );
    } else if (isInserting) {
      context.missing(_readingKmMeta);
    }
    if (data.containsKey('reading_date')) {
      context.handle(
        _readingDateMeta,
        readingDate.isAcceptableOrUnknown(
          data['reading_date']!,
          _readingDateMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_readingDateMeta);
    }
    if (data.containsKey('sequence')) {
      context.handle(
        _sequenceMeta,
        sequence.isAcceptableOrUnknown(data['sequence']!, _sequenceMeta),
      );
    } else if (isInserting) {
      context.missing(_sequenceMeta);
    }
    if (data.containsKey('source')) {
      context.handle(
        _sourceMeta,
        source.isAcceptableOrUnknown(data['source']!, _sourceMeta),
      );
    }
    if (data.containsKey('notes')) {
      context.handle(
        _notesMeta,
        notes.isAcceptableOrUnknown(data['notes']!, _notesMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  List<Set<GeneratedColumn>> get uniqueKeys => [
    {vehicleId, readingDate, readingKm},
  ];
  @override
  OdometerReading map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return OdometerReading(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      vehicleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}vehicle_id'],
      )!,
      readingKm: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}reading_km'],
      )!,
      readingDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}reading_date'],
      )!,
      sequence: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}sequence'],
      )!,
      source: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}source'],
      )!,
      notes: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}notes'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
    );
  }

  @override
  $OdometerReadingsTable createAlias(String alias) {
    return $OdometerReadingsTable(attachedDatabase, alias);
  }
}

class OdometerReading extends DataClass implements Insertable<OdometerReading> {
  final String id;
  final String vehicleId;
  final int readingKm;
  final String readingDate;
  final int sequence;
  final String source;
  final String? notes;
  final DateTime createdAt;
  final DateTime updatedAt;
  const OdometerReading({
    required this.id,
    required this.vehicleId,
    required this.readingKm,
    required this.readingDate,
    required this.sequence,
    required this.source,
    this.notes,
    required this.createdAt,
    required this.updatedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['vehicle_id'] = Variable<String>(vehicleId);
    map['reading_km'] = Variable<int>(readingKm);
    map['reading_date'] = Variable<String>(readingDate);
    map['sequence'] = Variable<int>(sequence);
    map['source'] = Variable<String>(source);
    if (!nullToAbsent || notes != null) {
      map['notes'] = Variable<String>(notes);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    return map;
  }

  OdometerReadingsCompanion toCompanion(bool nullToAbsent) {
    return OdometerReadingsCompanion(
      id: Value(id),
      vehicleId: Value(vehicleId),
      readingKm: Value(readingKm),
      readingDate: Value(readingDate),
      sequence: Value(sequence),
      source: Value(source),
      notes: notes == null && nullToAbsent
          ? const Value.absent()
          : Value(notes),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
    );
  }

  factory OdometerReading.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return OdometerReading(
      id: serializer.fromJson<String>(json['id']),
      vehicleId: serializer.fromJson<String>(json['vehicleId']),
      readingKm: serializer.fromJson<int>(json['readingKm']),
      readingDate: serializer.fromJson<String>(json['readingDate']),
      sequence: serializer.fromJson<int>(json['sequence']),
      source: serializer.fromJson<String>(json['source']),
      notes: serializer.fromJson<String?>(json['notes']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'vehicleId': serializer.toJson<String>(vehicleId),
      'readingKm': serializer.toJson<int>(readingKm),
      'readingDate': serializer.toJson<String>(readingDate),
      'sequence': serializer.toJson<int>(sequence),
      'source': serializer.toJson<String>(source),
      'notes': serializer.toJson<String?>(notes),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
    };
  }

  OdometerReading copyWith({
    String? id,
    String? vehicleId,
    int? readingKm,
    String? readingDate,
    int? sequence,
    String? source,
    Value<String?> notes = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
  }) => OdometerReading(
    id: id ?? this.id,
    vehicleId: vehicleId ?? this.vehicleId,
    readingKm: readingKm ?? this.readingKm,
    readingDate: readingDate ?? this.readingDate,
    sequence: sequence ?? this.sequence,
    source: source ?? this.source,
    notes: notes.present ? notes.value : this.notes,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
  );
  OdometerReading copyWithCompanion(OdometerReadingsCompanion data) {
    return OdometerReading(
      id: data.id.present ? data.id.value : this.id,
      vehicleId: data.vehicleId.present ? data.vehicleId.value : this.vehicleId,
      readingKm: data.readingKm.present ? data.readingKm.value : this.readingKm,
      readingDate: data.readingDate.present
          ? data.readingDate.value
          : this.readingDate,
      sequence: data.sequence.present ? data.sequence.value : this.sequence,
      source: data.source.present ? data.source.value : this.source,
      notes: data.notes.present ? data.notes.value : this.notes,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('OdometerReading(')
          ..write('id: $id, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('readingKm: $readingKm, ')
          ..write('readingDate: $readingDate, ')
          ..write('sequence: $sequence, ')
          ..write('source: $source, ')
          ..write('notes: $notes, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    vehicleId,
    readingKm,
    readingDate,
    sequence,
    source,
    notes,
    createdAt,
    updatedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is OdometerReading &&
          other.id == this.id &&
          other.vehicleId == this.vehicleId &&
          other.readingKm == this.readingKm &&
          other.readingDate == this.readingDate &&
          other.sequence == this.sequence &&
          other.source == this.source &&
          other.notes == this.notes &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt);
}

class OdometerReadingsCompanion extends UpdateCompanion<OdometerReading> {
  final Value<String> id;
  final Value<String> vehicleId;
  final Value<int> readingKm;
  final Value<String> readingDate;
  final Value<int> sequence;
  final Value<String> source;
  final Value<String?> notes;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<int> rowid;
  const OdometerReadingsCompanion({
    this.id = const Value.absent(),
    this.vehicleId = const Value.absent(),
    this.readingKm = const Value.absent(),
    this.readingDate = const Value.absent(),
    this.sequence = const Value.absent(),
    this.source = const Value.absent(),
    this.notes = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  OdometerReadingsCompanion.insert({
    required String id,
    required String vehicleId,
    required int readingKm,
    required String readingDate,
    required int sequence,
    this.source = const Value.absent(),
    this.notes = const Value.absent(),
    required DateTime createdAt,
    required DateTime updatedAt,
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       vehicleId = Value(vehicleId),
       readingKm = Value(readingKm),
       readingDate = Value(readingDate),
       sequence = Value(sequence),
       createdAt = Value(createdAt),
       updatedAt = Value(updatedAt);
  static Insertable<OdometerReading> custom({
    Expression<String>? id,
    Expression<String>? vehicleId,
    Expression<int>? readingKm,
    Expression<String>? readingDate,
    Expression<int>? sequence,
    Expression<String>? source,
    Expression<String>? notes,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (vehicleId != null) 'vehicle_id': vehicleId,
      if (readingKm != null) 'reading_km': readingKm,
      if (readingDate != null) 'reading_date': readingDate,
      if (sequence != null) 'sequence': sequence,
      if (source != null) 'source': source,
      if (notes != null) 'notes': notes,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  OdometerReadingsCompanion copyWith({
    Value<String>? id,
    Value<String>? vehicleId,
    Value<int>? readingKm,
    Value<String>? readingDate,
    Value<int>? sequence,
    Value<String>? source,
    Value<String?>? notes,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<int>? rowid,
  }) {
    return OdometerReadingsCompanion(
      id: id ?? this.id,
      vehicleId: vehicleId ?? this.vehicleId,
      readingKm: readingKm ?? this.readingKm,
      readingDate: readingDate ?? this.readingDate,
      sequence: sequence ?? this.sequence,
      source: source ?? this.source,
      notes: notes ?? this.notes,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (vehicleId.present) {
      map['vehicle_id'] = Variable<String>(vehicleId.value);
    }
    if (readingKm.present) {
      map['reading_km'] = Variable<int>(readingKm.value);
    }
    if (readingDate.present) {
      map['reading_date'] = Variable<String>(readingDate.value);
    }
    if (sequence.present) {
      map['sequence'] = Variable<int>(sequence.value);
    }
    if (source.present) {
      map['source'] = Variable<String>(source.value);
    }
    if (notes.present) {
      map['notes'] = Variable<String>(notes.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('OdometerReadingsCompanion(')
          ..write('id: $id, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('readingKm: $readingKm, ')
          ..write('readingDate: $readingDate, ')
          ..write('sequence: $sequence, ')
          ..write('source: $source, ')
          ..write('notes: $notes, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $AppSettingsTable extends AppSettings
    with TableInfo<$AppSettingsTable, AppSetting> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $AppSettingsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _themeMeta = const VerificationMeta('theme');
  @override
  late final GeneratedColumn<String> theme = GeneratedColumn<String>(
    'theme',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('system'),
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _activeVehicleIdMeta = const VerificationMeta(
    'activeVehicleId',
  );
  @override
  late final GeneratedColumn<String> activeVehicleId = GeneratedColumn<String>(
    'active_vehicle_id',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES vehicles (id)',
    ),
  );
  @override
  List<GeneratedColumn> get $columns => [id, theme, updatedAt, activeVehicleId];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'app_settings';
  @override
  VerificationContext validateIntegrity(
    Insertable<AppSetting> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('theme')) {
      context.handle(
        _themeMeta,
        theme.isAcceptableOrUnknown(data['theme']!, _themeMeta),
      );
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    if (data.containsKey('active_vehicle_id')) {
      context.handle(
        _activeVehicleIdMeta,
        activeVehicleId.isAcceptableOrUnknown(
          data['active_vehicle_id']!,
          _activeVehicleIdMeta,
        ),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  AppSetting map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return AppSetting(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      theme: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}theme'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      activeVehicleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}active_vehicle_id'],
      ),
    );
  }

  @override
  $AppSettingsTable createAlias(String alias) {
    return $AppSettingsTable(attachedDatabase, alias);
  }
}

class AppSetting extends DataClass implements Insertable<AppSetting> {
  final String id;
  final String theme;
  final DateTime updatedAt;
  final String? activeVehicleId;
  const AppSetting({
    required this.id,
    required this.theme,
    required this.updatedAt,
    this.activeVehicleId,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['theme'] = Variable<String>(theme);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || activeVehicleId != null) {
      map['active_vehicle_id'] = Variable<String>(activeVehicleId);
    }
    return map;
  }

  AppSettingsCompanion toCompanion(bool nullToAbsent) {
    return AppSettingsCompanion(
      id: Value(id),
      theme: Value(theme),
      updatedAt: Value(updatedAt),
      activeVehicleId: activeVehicleId == null && nullToAbsent
          ? const Value.absent()
          : Value(activeVehicleId),
    );
  }

  factory AppSetting.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return AppSetting(
      id: serializer.fromJson<String>(json['id']),
      theme: serializer.fromJson<String>(json['theme']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      activeVehicleId: serializer.fromJson<String?>(json['activeVehicleId']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'theme': serializer.toJson<String>(theme),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'activeVehicleId': serializer.toJson<String?>(activeVehicleId),
    };
  }

  AppSetting copyWith({
    String? id,
    String? theme,
    DateTime? updatedAt,
    Value<String?> activeVehicleId = const Value.absent(),
  }) => AppSetting(
    id: id ?? this.id,
    theme: theme ?? this.theme,
    updatedAt: updatedAt ?? this.updatedAt,
    activeVehicleId: activeVehicleId.present
        ? activeVehicleId.value
        : this.activeVehicleId,
  );
  AppSetting copyWithCompanion(AppSettingsCompanion data) {
    return AppSetting(
      id: data.id.present ? data.id.value : this.id,
      theme: data.theme.present ? data.theme.value : this.theme,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      activeVehicleId: data.activeVehicleId.present
          ? data.activeVehicleId.value
          : this.activeVehicleId,
    );
  }

  @override
  String toString() {
    return (StringBuffer('AppSetting(')
          ..write('id: $id, ')
          ..write('theme: $theme, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('activeVehicleId: $activeVehicleId')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(id, theme, updatedAt, activeVehicleId);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is AppSetting &&
          other.id == this.id &&
          other.theme == this.theme &&
          other.updatedAt == this.updatedAt &&
          other.activeVehicleId == this.activeVehicleId);
}

class AppSettingsCompanion extends UpdateCompanion<AppSetting> {
  final Value<String> id;
  final Value<String> theme;
  final Value<DateTime> updatedAt;
  final Value<String?> activeVehicleId;
  final Value<int> rowid;
  const AppSettingsCompanion({
    this.id = const Value.absent(),
    this.theme = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.activeVehicleId = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  AppSettingsCompanion.insert({
    required String id,
    this.theme = const Value.absent(),
    required DateTime updatedAt,
    this.activeVehicleId = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       updatedAt = Value(updatedAt);
  static Insertable<AppSetting> custom({
    Expression<String>? id,
    Expression<String>? theme,
    Expression<DateTime>? updatedAt,
    Expression<String>? activeVehicleId,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (theme != null) 'theme': theme,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (activeVehicleId != null) 'active_vehicle_id': activeVehicleId,
      if (rowid != null) 'rowid': rowid,
    });
  }

  AppSettingsCompanion copyWith({
    Value<String>? id,
    Value<String>? theme,
    Value<DateTime>? updatedAt,
    Value<String?>? activeVehicleId,
    Value<int>? rowid,
  }) {
    return AppSettingsCompanion(
      id: id ?? this.id,
      theme: theme ?? this.theme,
      updatedAt: updatedAt ?? this.updatedAt,
      activeVehicleId: activeVehicleId ?? this.activeVehicleId,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (theme.present) {
      map['theme'] = Variable<String>(theme.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (activeVehicleId.present) {
      map['active_vehicle_id'] = Variable<String>(activeVehicleId.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('AppSettingsCompanion(')
          ..write('id: $id, ')
          ..write('theme: $theme, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('activeVehicleId: $activeVehicleId, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $MaintenanceTemplatesTable extends MaintenanceTemplates
    with TableInfo<$MaintenanceTemplatesTable, MaintenanceTemplate> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $MaintenanceTemplatesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _nameMeta = const VerificationMeta('name');
  @override
  late final GeneratedColumn<String> name = GeneratedColumn<String>(
    'name',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _intervalKmMeta = const VerificationMeta(
    'intervalKm',
  );
  @override
  late final GeneratedColumn<int> intervalKm = GeneratedColumn<int>(
    'interval_km',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _intervalValueMeta = const VerificationMeta(
    'intervalValue',
  );
  @override
  late final GeneratedColumn<int> intervalValue = GeneratedColumn<int>(
    'interval_value',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _intervalUnitMeta = const VerificationMeta(
    'intervalUnit',
  );
  @override
  late final GeneratedColumn<String> intervalUnit = GeneratedColumn<String>(
    'interval_unit',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _warningKmMeta = const VerificationMeta(
    'warningKm',
  );
  @override
  late final GeneratedColumn<int> warningKm = GeneratedColumn<int>(
    'warning_km',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
    defaultValue: const Constant(0),
  );
  static const VerificationMeta _warningDaysMeta = const VerificationMeta(
    'warningDays',
  );
  @override
  late final GeneratedColumn<int> warningDays = GeneratedColumn<int>(
    'warning_days',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
    defaultValue: const Constant(0),
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    name,
    intervalKm,
    intervalValue,
    intervalUnit,
    warningKm,
    warningDays,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'maintenance_templates';
  @override
  VerificationContext validateIntegrity(
    Insertable<MaintenanceTemplate> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('name')) {
      context.handle(
        _nameMeta,
        name.isAcceptableOrUnknown(data['name']!, _nameMeta),
      );
    } else if (isInserting) {
      context.missing(_nameMeta);
    }
    if (data.containsKey('interval_km')) {
      context.handle(
        _intervalKmMeta,
        intervalKm.isAcceptableOrUnknown(data['interval_km']!, _intervalKmMeta),
      );
    }
    if (data.containsKey('interval_value')) {
      context.handle(
        _intervalValueMeta,
        intervalValue.isAcceptableOrUnknown(
          data['interval_value']!,
          _intervalValueMeta,
        ),
      );
    }
    if (data.containsKey('interval_unit')) {
      context.handle(
        _intervalUnitMeta,
        intervalUnit.isAcceptableOrUnknown(
          data['interval_unit']!,
          _intervalUnitMeta,
        ),
      );
    }
    if (data.containsKey('warning_km')) {
      context.handle(
        _warningKmMeta,
        warningKm.isAcceptableOrUnknown(data['warning_km']!, _warningKmMeta),
      );
    }
    if (data.containsKey('warning_days')) {
      context.handle(
        _warningDaysMeta,
        warningDays.isAcceptableOrUnknown(
          data['warning_days']!,
          _warningDaysMeta,
        ),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  MaintenanceTemplate map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return MaintenanceTemplate(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      name: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}name'],
      )!,
      intervalKm: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}interval_km'],
      ),
      intervalValue: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}interval_value'],
      ),
      intervalUnit: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}interval_unit'],
      ),
      warningKm: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}warning_km'],
      )!,
      warningDays: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}warning_days'],
      )!,
    );
  }

  @override
  $MaintenanceTemplatesTable createAlias(String alias) {
    return $MaintenanceTemplatesTable(attachedDatabase, alias);
  }
}

class MaintenanceTemplate extends DataClass
    implements Insertable<MaintenanceTemplate> {
  final String id;
  final String name;
  final int? intervalKm;
  final int? intervalValue;
  final String? intervalUnit;
  final int warningKm;
  final int warningDays;
  const MaintenanceTemplate({
    required this.id,
    required this.name,
    this.intervalKm,
    this.intervalValue,
    this.intervalUnit,
    required this.warningKm,
    required this.warningDays,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['name'] = Variable<String>(name);
    if (!nullToAbsent || intervalKm != null) {
      map['interval_km'] = Variable<int>(intervalKm);
    }
    if (!nullToAbsent || intervalValue != null) {
      map['interval_value'] = Variable<int>(intervalValue);
    }
    if (!nullToAbsent || intervalUnit != null) {
      map['interval_unit'] = Variable<String>(intervalUnit);
    }
    map['warning_km'] = Variable<int>(warningKm);
    map['warning_days'] = Variable<int>(warningDays);
    return map;
  }

  MaintenanceTemplatesCompanion toCompanion(bool nullToAbsent) {
    return MaintenanceTemplatesCompanion(
      id: Value(id),
      name: Value(name),
      intervalKm: intervalKm == null && nullToAbsent
          ? const Value.absent()
          : Value(intervalKm),
      intervalValue: intervalValue == null && nullToAbsent
          ? const Value.absent()
          : Value(intervalValue),
      intervalUnit: intervalUnit == null && nullToAbsent
          ? const Value.absent()
          : Value(intervalUnit),
      warningKm: Value(warningKm),
      warningDays: Value(warningDays),
    );
  }

  factory MaintenanceTemplate.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return MaintenanceTemplate(
      id: serializer.fromJson<String>(json['id']),
      name: serializer.fromJson<String>(json['name']),
      intervalKm: serializer.fromJson<int?>(json['intervalKm']),
      intervalValue: serializer.fromJson<int?>(json['intervalValue']),
      intervalUnit: serializer.fromJson<String?>(json['intervalUnit']),
      warningKm: serializer.fromJson<int>(json['warningKm']),
      warningDays: serializer.fromJson<int>(json['warningDays']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'name': serializer.toJson<String>(name),
      'intervalKm': serializer.toJson<int?>(intervalKm),
      'intervalValue': serializer.toJson<int?>(intervalValue),
      'intervalUnit': serializer.toJson<String?>(intervalUnit),
      'warningKm': serializer.toJson<int>(warningKm),
      'warningDays': serializer.toJson<int>(warningDays),
    };
  }

  MaintenanceTemplate copyWith({
    String? id,
    String? name,
    Value<int?> intervalKm = const Value.absent(),
    Value<int?> intervalValue = const Value.absent(),
    Value<String?> intervalUnit = const Value.absent(),
    int? warningKm,
    int? warningDays,
  }) => MaintenanceTemplate(
    id: id ?? this.id,
    name: name ?? this.name,
    intervalKm: intervalKm.present ? intervalKm.value : this.intervalKm,
    intervalValue: intervalValue.present
        ? intervalValue.value
        : this.intervalValue,
    intervalUnit: intervalUnit.present ? intervalUnit.value : this.intervalUnit,
    warningKm: warningKm ?? this.warningKm,
    warningDays: warningDays ?? this.warningDays,
  );
  MaintenanceTemplate copyWithCompanion(MaintenanceTemplatesCompanion data) {
    return MaintenanceTemplate(
      id: data.id.present ? data.id.value : this.id,
      name: data.name.present ? data.name.value : this.name,
      intervalKm: data.intervalKm.present
          ? data.intervalKm.value
          : this.intervalKm,
      intervalValue: data.intervalValue.present
          ? data.intervalValue.value
          : this.intervalValue,
      intervalUnit: data.intervalUnit.present
          ? data.intervalUnit.value
          : this.intervalUnit,
      warningKm: data.warningKm.present ? data.warningKm.value : this.warningKm,
      warningDays: data.warningDays.present
          ? data.warningDays.value
          : this.warningDays,
    );
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceTemplate(')
          ..write('id: $id, ')
          ..write('name: $name, ')
          ..write('intervalKm: $intervalKm, ')
          ..write('intervalValue: $intervalValue, ')
          ..write('intervalUnit: $intervalUnit, ')
          ..write('warningKm: $warningKm, ')
          ..write('warningDays: $warningDays')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    name,
    intervalKm,
    intervalValue,
    intervalUnit,
    warningKm,
    warningDays,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is MaintenanceTemplate &&
          other.id == this.id &&
          other.name == this.name &&
          other.intervalKm == this.intervalKm &&
          other.intervalValue == this.intervalValue &&
          other.intervalUnit == this.intervalUnit &&
          other.warningKm == this.warningKm &&
          other.warningDays == this.warningDays);
}

class MaintenanceTemplatesCompanion
    extends UpdateCompanion<MaintenanceTemplate> {
  final Value<String> id;
  final Value<String> name;
  final Value<int?> intervalKm;
  final Value<int?> intervalValue;
  final Value<String?> intervalUnit;
  final Value<int> warningKm;
  final Value<int> warningDays;
  final Value<int> rowid;
  const MaintenanceTemplatesCompanion({
    this.id = const Value.absent(),
    this.name = const Value.absent(),
    this.intervalKm = const Value.absent(),
    this.intervalValue = const Value.absent(),
    this.intervalUnit = const Value.absent(),
    this.warningKm = const Value.absent(),
    this.warningDays = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  MaintenanceTemplatesCompanion.insert({
    required String id,
    required String name,
    this.intervalKm = const Value.absent(),
    this.intervalValue = const Value.absent(),
    this.intervalUnit = const Value.absent(),
    this.warningKm = const Value.absent(),
    this.warningDays = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       name = Value(name);
  static Insertable<MaintenanceTemplate> custom({
    Expression<String>? id,
    Expression<String>? name,
    Expression<int>? intervalKm,
    Expression<int>? intervalValue,
    Expression<String>? intervalUnit,
    Expression<int>? warningKm,
    Expression<int>? warningDays,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (name != null) 'name': name,
      if (intervalKm != null) 'interval_km': intervalKm,
      if (intervalValue != null) 'interval_value': intervalValue,
      if (intervalUnit != null) 'interval_unit': intervalUnit,
      if (warningKm != null) 'warning_km': warningKm,
      if (warningDays != null) 'warning_days': warningDays,
      if (rowid != null) 'rowid': rowid,
    });
  }

  MaintenanceTemplatesCompanion copyWith({
    Value<String>? id,
    Value<String>? name,
    Value<int?>? intervalKm,
    Value<int?>? intervalValue,
    Value<String?>? intervalUnit,
    Value<int>? warningKm,
    Value<int>? warningDays,
    Value<int>? rowid,
  }) {
    return MaintenanceTemplatesCompanion(
      id: id ?? this.id,
      name: name ?? this.name,
      intervalKm: intervalKm ?? this.intervalKm,
      intervalValue: intervalValue ?? this.intervalValue,
      intervalUnit: intervalUnit ?? this.intervalUnit,
      warningKm: warningKm ?? this.warningKm,
      warningDays: warningDays ?? this.warningDays,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (name.present) {
      map['name'] = Variable<String>(name.value);
    }
    if (intervalKm.present) {
      map['interval_km'] = Variable<int>(intervalKm.value);
    }
    if (intervalValue.present) {
      map['interval_value'] = Variable<int>(intervalValue.value);
    }
    if (intervalUnit.present) {
      map['interval_unit'] = Variable<String>(intervalUnit.value);
    }
    if (warningKm.present) {
      map['warning_km'] = Variable<int>(warningKm.value);
    }
    if (warningDays.present) {
      map['warning_days'] = Variable<int>(warningDays.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceTemplatesCompanion(')
          ..write('id: $id, ')
          ..write('name: $name, ')
          ..write('intervalKm: $intervalKm, ')
          ..write('intervalValue: $intervalValue, ')
          ..write('intervalUnit: $intervalUnit, ')
          ..write('warningKm: $warningKm, ')
          ..write('warningDays: $warningDays, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $MaintenanceSchedulesTable extends MaintenanceSchedules
    with TableInfo<$MaintenanceSchedulesTable, MaintenanceSchedule> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $MaintenanceSchedulesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _vehicleIdMeta = const VerificationMeta(
    'vehicleId',
  );
  @override
  late final GeneratedColumn<String> vehicleId = GeneratedColumn<String>(
    'vehicle_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES vehicles (id)',
    ),
  );
  static const VerificationMeta _nameMeta = const VerificationMeta('name');
  @override
  late final GeneratedColumn<String> name = GeneratedColumn<String>(
    'name',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _intervalKmMeta = const VerificationMeta(
    'intervalKm',
  );
  @override
  late final GeneratedColumn<int> intervalKm = GeneratedColumn<int>(
    'interval_km',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _intervalValueMeta = const VerificationMeta(
    'intervalValue',
  );
  @override
  late final GeneratedColumn<int> intervalValue = GeneratedColumn<int>(
    'interval_value',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _intervalUnitMeta = const VerificationMeta(
    'intervalUnit',
  );
  @override
  late final GeneratedColumn<String> intervalUnit = GeneratedColumn<String>(
    'interval_unit',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _initialDateMeta = const VerificationMeta(
    'initialDate',
  );
  @override
  late final GeneratedColumn<String> initialDate = GeneratedColumn<String>(
    'initial_date',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _initialKmMeta = const VerificationMeta(
    'initialKm',
  );
  @override
  late final GeneratedColumn<int> initialKm = GeneratedColumn<int>(
    'initial_km',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _warningKmMeta = const VerificationMeta(
    'warningKm',
  );
  @override
  late final GeneratedColumn<int> warningKm = GeneratedColumn<int>(
    'warning_km',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
    defaultValue: const Constant(0),
  );
  static const VerificationMeta _warningDaysMeta = const VerificationMeta(
    'warningDays',
  );
  @override
  late final GeneratedColumn<int> warningDays = GeneratedColumn<int>(
    'warning_days',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
    defaultValue: const Constant(0),
  );
  static const VerificationMeta _enabledMeta = const VerificationMeta(
    'enabled',
  );
  @override
  late final GeneratedColumn<bool> enabled = GeneratedColumn<bool>(
    'enabled',
    aliasedName,
    false,
    type: DriftSqlType.bool,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'CHECK ("enabled" IN (0, 1))',
    ),
    defaultValue: const Constant(true),
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _templateIdMeta = const VerificationMeta(
    'templateId',
  );
  @override
  late final GeneratedColumn<String> templateId = GeneratedColumn<String>(
    'template_id',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES maintenance_templates (id)',
    ),
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    vehicleId,
    name,
    intervalKm,
    intervalValue,
    intervalUnit,
    initialDate,
    initialKm,
    warningKm,
    warningDays,
    enabled,
    createdAt,
    updatedAt,
    templateId,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'maintenance_schedules';
  @override
  VerificationContext validateIntegrity(
    Insertable<MaintenanceSchedule> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('vehicle_id')) {
      context.handle(
        _vehicleIdMeta,
        vehicleId.isAcceptableOrUnknown(data['vehicle_id']!, _vehicleIdMeta),
      );
    } else if (isInserting) {
      context.missing(_vehicleIdMeta);
    }
    if (data.containsKey('name')) {
      context.handle(
        _nameMeta,
        name.isAcceptableOrUnknown(data['name']!, _nameMeta),
      );
    } else if (isInserting) {
      context.missing(_nameMeta);
    }
    if (data.containsKey('interval_km')) {
      context.handle(
        _intervalKmMeta,
        intervalKm.isAcceptableOrUnknown(data['interval_km']!, _intervalKmMeta),
      );
    }
    if (data.containsKey('interval_value')) {
      context.handle(
        _intervalValueMeta,
        intervalValue.isAcceptableOrUnknown(
          data['interval_value']!,
          _intervalValueMeta,
        ),
      );
    }
    if (data.containsKey('interval_unit')) {
      context.handle(
        _intervalUnitMeta,
        intervalUnit.isAcceptableOrUnknown(
          data['interval_unit']!,
          _intervalUnitMeta,
        ),
      );
    }
    if (data.containsKey('initial_date')) {
      context.handle(
        _initialDateMeta,
        initialDate.isAcceptableOrUnknown(
          data['initial_date']!,
          _initialDateMeta,
        ),
      );
    }
    if (data.containsKey('initial_km')) {
      context.handle(
        _initialKmMeta,
        initialKm.isAcceptableOrUnknown(data['initial_km']!, _initialKmMeta),
      );
    }
    if (data.containsKey('warning_km')) {
      context.handle(
        _warningKmMeta,
        warningKm.isAcceptableOrUnknown(data['warning_km']!, _warningKmMeta),
      );
    }
    if (data.containsKey('warning_days')) {
      context.handle(
        _warningDaysMeta,
        warningDays.isAcceptableOrUnknown(
          data['warning_days']!,
          _warningDaysMeta,
        ),
      );
    }
    if (data.containsKey('enabled')) {
      context.handle(
        _enabledMeta,
        enabled.isAcceptableOrUnknown(data['enabled']!, _enabledMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    if (data.containsKey('template_id')) {
      context.handle(
        _templateIdMeta,
        templateId.isAcceptableOrUnknown(data['template_id']!, _templateIdMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  MaintenanceSchedule map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return MaintenanceSchedule(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      vehicleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}vehicle_id'],
      )!,
      name: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}name'],
      )!,
      intervalKm: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}interval_km'],
      ),
      intervalValue: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}interval_value'],
      ),
      intervalUnit: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}interval_unit'],
      ),
      initialDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}initial_date'],
      ),
      initialKm: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}initial_km'],
      ),
      warningKm: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}warning_km'],
      )!,
      warningDays: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}warning_days'],
      )!,
      enabled: attachedDatabase.typeMapping.read(
        DriftSqlType.bool,
        data['${effectivePrefix}enabled'],
      )!,
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
      templateId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}template_id'],
      ),
    );
  }

  @override
  $MaintenanceSchedulesTable createAlias(String alias) {
    return $MaintenanceSchedulesTable(attachedDatabase, alias);
  }
}

class MaintenanceSchedule extends DataClass
    implements Insertable<MaintenanceSchedule> {
  final String id;
  final String vehicleId;
  final String name;
  final int? intervalKm;
  final int? intervalValue;
  final String? intervalUnit;
  final String? initialDate;
  final int? initialKm;
  final int warningKm;
  final int warningDays;
  final bool enabled;
  final DateTime createdAt;
  final DateTime updatedAt;
  final String? templateId;
  const MaintenanceSchedule({
    required this.id,
    required this.vehicleId,
    required this.name,
    this.intervalKm,
    this.intervalValue,
    this.intervalUnit,
    this.initialDate,
    this.initialKm,
    required this.warningKm,
    required this.warningDays,
    required this.enabled,
    required this.createdAt,
    required this.updatedAt,
    this.templateId,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['vehicle_id'] = Variable<String>(vehicleId);
    map['name'] = Variable<String>(name);
    if (!nullToAbsent || intervalKm != null) {
      map['interval_km'] = Variable<int>(intervalKm);
    }
    if (!nullToAbsent || intervalValue != null) {
      map['interval_value'] = Variable<int>(intervalValue);
    }
    if (!nullToAbsent || intervalUnit != null) {
      map['interval_unit'] = Variable<String>(intervalUnit);
    }
    if (!nullToAbsent || initialDate != null) {
      map['initial_date'] = Variable<String>(initialDate);
    }
    if (!nullToAbsent || initialKm != null) {
      map['initial_km'] = Variable<int>(initialKm);
    }
    map['warning_km'] = Variable<int>(warningKm);
    map['warning_days'] = Variable<int>(warningDays);
    map['enabled'] = Variable<bool>(enabled);
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    if (!nullToAbsent || templateId != null) {
      map['template_id'] = Variable<String>(templateId);
    }
    return map;
  }

  MaintenanceSchedulesCompanion toCompanion(bool nullToAbsent) {
    return MaintenanceSchedulesCompanion(
      id: Value(id),
      vehicleId: Value(vehicleId),
      name: Value(name),
      intervalKm: intervalKm == null && nullToAbsent
          ? const Value.absent()
          : Value(intervalKm),
      intervalValue: intervalValue == null && nullToAbsent
          ? const Value.absent()
          : Value(intervalValue),
      intervalUnit: intervalUnit == null && nullToAbsent
          ? const Value.absent()
          : Value(intervalUnit),
      initialDate: initialDate == null && nullToAbsent
          ? const Value.absent()
          : Value(initialDate),
      initialKm: initialKm == null && nullToAbsent
          ? const Value.absent()
          : Value(initialKm),
      warningKm: Value(warningKm),
      warningDays: Value(warningDays),
      enabled: Value(enabled),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
      templateId: templateId == null && nullToAbsent
          ? const Value.absent()
          : Value(templateId),
    );
  }

  factory MaintenanceSchedule.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return MaintenanceSchedule(
      id: serializer.fromJson<String>(json['id']),
      vehicleId: serializer.fromJson<String>(json['vehicleId']),
      name: serializer.fromJson<String>(json['name']),
      intervalKm: serializer.fromJson<int?>(json['intervalKm']),
      intervalValue: serializer.fromJson<int?>(json['intervalValue']),
      intervalUnit: serializer.fromJson<String?>(json['intervalUnit']),
      initialDate: serializer.fromJson<String?>(json['initialDate']),
      initialKm: serializer.fromJson<int?>(json['initialKm']),
      warningKm: serializer.fromJson<int>(json['warningKm']),
      warningDays: serializer.fromJson<int>(json['warningDays']),
      enabled: serializer.fromJson<bool>(json['enabled']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
      templateId: serializer.fromJson<String?>(json['templateId']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'vehicleId': serializer.toJson<String>(vehicleId),
      'name': serializer.toJson<String>(name),
      'intervalKm': serializer.toJson<int?>(intervalKm),
      'intervalValue': serializer.toJson<int?>(intervalValue),
      'intervalUnit': serializer.toJson<String?>(intervalUnit),
      'initialDate': serializer.toJson<String?>(initialDate),
      'initialKm': serializer.toJson<int?>(initialKm),
      'warningKm': serializer.toJson<int>(warningKm),
      'warningDays': serializer.toJson<int>(warningDays),
      'enabled': serializer.toJson<bool>(enabled),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
      'templateId': serializer.toJson<String?>(templateId),
    };
  }

  MaintenanceSchedule copyWith({
    String? id,
    String? vehicleId,
    String? name,
    Value<int?> intervalKm = const Value.absent(),
    Value<int?> intervalValue = const Value.absent(),
    Value<String?> intervalUnit = const Value.absent(),
    Value<String?> initialDate = const Value.absent(),
    Value<int?> initialKm = const Value.absent(),
    int? warningKm,
    int? warningDays,
    bool? enabled,
    DateTime? createdAt,
    DateTime? updatedAt,
    Value<String?> templateId = const Value.absent(),
  }) => MaintenanceSchedule(
    id: id ?? this.id,
    vehicleId: vehicleId ?? this.vehicleId,
    name: name ?? this.name,
    intervalKm: intervalKm.present ? intervalKm.value : this.intervalKm,
    intervalValue: intervalValue.present
        ? intervalValue.value
        : this.intervalValue,
    intervalUnit: intervalUnit.present ? intervalUnit.value : this.intervalUnit,
    initialDate: initialDate.present ? initialDate.value : this.initialDate,
    initialKm: initialKm.present ? initialKm.value : this.initialKm,
    warningKm: warningKm ?? this.warningKm,
    warningDays: warningDays ?? this.warningDays,
    enabled: enabled ?? this.enabled,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
    templateId: templateId.present ? templateId.value : this.templateId,
  );
  MaintenanceSchedule copyWithCompanion(MaintenanceSchedulesCompanion data) {
    return MaintenanceSchedule(
      id: data.id.present ? data.id.value : this.id,
      vehicleId: data.vehicleId.present ? data.vehicleId.value : this.vehicleId,
      name: data.name.present ? data.name.value : this.name,
      intervalKm: data.intervalKm.present
          ? data.intervalKm.value
          : this.intervalKm,
      intervalValue: data.intervalValue.present
          ? data.intervalValue.value
          : this.intervalValue,
      intervalUnit: data.intervalUnit.present
          ? data.intervalUnit.value
          : this.intervalUnit,
      initialDate: data.initialDate.present
          ? data.initialDate.value
          : this.initialDate,
      initialKm: data.initialKm.present ? data.initialKm.value : this.initialKm,
      warningKm: data.warningKm.present ? data.warningKm.value : this.warningKm,
      warningDays: data.warningDays.present
          ? data.warningDays.value
          : this.warningDays,
      enabled: data.enabled.present ? data.enabled.value : this.enabled,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
      templateId: data.templateId.present
          ? data.templateId.value
          : this.templateId,
    );
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceSchedule(')
          ..write('id: $id, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('name: $name, ')
          ..write('intervalKm: $intervalKm, ')
          ..write('intervalValue: $intervalValue, ')
          ..write('intervalUnit: $intervalUnit, ')
          ..write('initialDate: $initialDate, ')
          ..write('initialKm: $initialKm, ')
          ..write('warningKm: $warningKm, ')
          ..write('warningDays: $warningDays, ')
          ..write('enabled: $enabled, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('templateId: $templateId')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    vehicleId,
    name,
    intervalKm,
    intervalValue,
    intervalUnit,
    initialDate,
    initialKm,
    warningKm,
    warningDays,
    enabled,
    createdAt,
    updatedAt,
    templateId,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is MaintenanceSchedule &&
          other.id == this.id &&
          other.vehicleId == this.vehicleId &&
          other.name == this.name &&
          other.intervalKm == this.intervalKm &&
          other.intervalValue == this.intervalValue &&
          other.intervalUnit == this.intervalUnit &&
          other.initialDate == this.initialDate &&
          other.initialKm == this.initialKm &&
          other.warningKm == this.warningKm &&
          other.warningDays == this.warningDays &&
          other.enabled == this.enabled &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt &&
          other.templateId == this.templateId);
}

class MaintenanceSchedulesCompanion
    extends UpdateCompanion<MaintenanceSchedule> {
  final Value<String> id;
  final Value<String> vehicleId;
  final Value<String> name;
  final Value<int?> intervalKm;
  final Value<int?> intervalValue;
  final Value<String?> intervalUnit;
  final Value<String?> initialDate;
  final Value<int?> initialKm;
  final Value<int> warningKm;
  final Value<int> warningDays;
  final Value<bool> enabled;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<String?> templateId;
  final Value<int> rowid;
  const MaintenanceSchedulesCompanion({
    this.id = const Value.absent(),
    this.vehicleId = const Value.absent(),
    this.name = const Value.absent(),
    this.intervalKm = const Value.absent(),
    this.intervalValue = const Value.absent(),
    this.intervalUnit = const Value.absent(),
    this.initialDate = const Value.absent(),
    this.initialKm = const Value.absent(),
    this.warningKm = const Value.absent(),
    this.warningDays = const Value.absent(),
    this.enabled = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.templateId = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  MaintenanceSchedulesCompanion.insert({
    required String id,
    required String vehicleId,
    required String name,
    this.intervalKm = const Value.absent(),
    this.intervalValue = const Value.absent(),
    this.intervalUnit = const Value.absent(),
    this.initialDate = const Value.absent(),
    this.initialKm = const Value.absent(),
    this.warningKm = const Value.absent(),
    this.warningDays = const Value.absent(),
    this.enabled = const Value.absent(),
    required DateTime createdAt,
    required DateTime updatedAt,
    this.templateId = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       vehicleId = Value(vehicleId),
       name = Value(name),
       createdAt = Value(createdAt),
       updatedAt = Value(updatedAt);
  static Insertable<MaintenanceSchedule> custom({
    Expression<String>? id,
    Expression<String>? vehicleId,
    Expression<String>? name,
    Expression<int>? intervalKm,
    Expression<int>? intervalValue,
    Expression<String>? intervalUnit,
    Expression<String>? initialDate,
    Expression<int>? initialKm,
    Expression<int>? warningKm,
    Expression<int>? warningDays,
    Expression<bool>? enabled,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<String>? templateId,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (vehicleId != null) 'vehicle_id': vehicleId,
      if (name != null) 'name': name,
      if (intervalKm != null) 'interval_km': intervalKm,
      if (intervalValue != null) 'interval_value': intervalValue,
      if (intervalUnit != null) 'interval_unit': intervalUnit,
      if (initialDate != null) 'initial_date': initialDate,
      if (initialKm != null) 'initial_km': initialKm,
      if (warningKm != null) 'warning_km': warningKm,
      if (warningDays != null) 'warning_days': warningDays,
      if (enabled != null) 'enabled': enabled,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (templateId != null) 'template_id': templateId,
      if (rowid != null) 'rowid': rowid,
    });
  }

  MaintenanceSchedulesCompanion copyWith({
    Value<String>? id,
    Value<String>? vehicleId,
    Value<String>? name,
    Value<int?>? intervalKm,
    Value<int?>? intervalValue,
    Value<String?>? intervalUnit,
    Value<String?>? initialDate,
    Value<int?>? initialKm,
    Value<int>? warningKm,
    Value<int>? warningDays,
    Value<bool>? enabled,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<String?>? templateId,
    Value<int>? rowid,
  }) {
    return MaintenanceSchedulesCompanion(
      id: id ?? this.id,
      vehicleId: vehicleId ?? this.vehicleId,
      name: name ?? this.name,
      intervalKm: intervalKm ?? this.intervalKm,
      intervalValue: intervalValue ?? this.intervalValue,
      intervalUnit: intervalUnit ?? this.intervalUnit,
      initialDate: initialDate ?? this.initialDate,
      initialKm: initialKm ?? this.initialKm,
      warningKm: warningKm ?? this.warningKm,
      warningDays: warningDays ?? this.warningDays,
      enabled: enabled ?? this.enabled,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      templateId: templateId ?? this.templateId,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (vehicleId.present) {
      map['vehicle_id'] = Variable<String>(vehicleId.value);
    }
    if (name.present) {
      map['name'] = Variable<String>(name.value);
    }
    if (intervalKm.present) {
      map['interval_km'] = Variable<int>(intervalKm.value);
    }
    if (intervalValue.present) {
      map['interval_value'] = Variable<int>(intervalValue.value);
    }
    if (intervalUnit.present) {
      map['interval_unit'] = Variable<String>(intervalUnit.value);
    }
    if (initialDate.present) {
      map['initial_date'] = Variable<String>(initialDate.value);
    }
    if (initialKm.present) {
      map['initial_km'] = Variable<int>(initialKm.value);
    }
    if (warningKm.present) {
      map['warning_km'] = Variable<int>(warningKm.value);
    }
    if (warningDays.present) {
      map['warning_days'] = Variable<int>(warningDays.value);
    }
    if (enabled.present) {
      map['enabled'] = Variable<bool>(enabled.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (templateId.present) {
      map['template_id'] = Variable<String>(templateId.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceSchedulesCompanion(')
          ..write('id: $id, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('name: $name, ')
          ..write('intervalKm: $intervalKm, ')
          ..write('intervalValue: $intervalValue, ')
          ..write('intervalUnit: $intervalUnit, ')
          ..write('initialDate: $initialDate, ')
          ..write('initialKm: $initialKm, ')
          ..write('warningKm: $warningKm, ')
          ..write('warningDays: $warningDays, ')
          ..write('enabled: $enabled, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('templateId: $templateId, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $ServiceRecordsTable extends ServiceRecords
    with TableInfo<$ServiceRecordsTable, ServiceRecord> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $ServiceRecordsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _vehicleIdMeta = const VerificationMeta(
    'vehicleId',
  );
  @override
  late final GeneratedColumn<String> vehicleId = GeneratedColumn<String>(
    'vehicle_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES vehicles (id)',
    ),
  );
  static const VerificationMeta _serviceDateMeta = const VerificationMeta(
    'serviceDate',
  );
  @override
  late final GeneratedColumn<String> serviceDate = GeneratedColumn<String>(
    'service_date',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _odometerReadingIdMeta = const VerificationMeta(
    'odometerReadingId',
  );
  @override
  late final GeneratedColumn<String> odometerReadingId =
      GeneratedColumn<String>(
        'odometer_reading_id',
        aliasedName,
        true,
        type: DriftSqlType.string,
        requiredDuringInsert: false,
        defaultConstraints: GeneratedColumn.constraintIsAlways(
          'REFERENCES odometer_readings (id)',
        ),
      );
  static const VerificationMeta _workshopNameMeta = const VerificationMeta(
    'workshopName',
  );
  @override
  late final GeneratedColumn<String> workshopName = GeneratedColumn<String>(
    'workshop_name',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _complaintMeta = const VerificationMeta(
    'complaint',
  );
  @override
  late final GeneratedColumn<String> complaint = GeneratedColumn<String>(
    'complaint',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _notesMeta = const VerificationMeta('notes');
  @override
  late final GeneratedColumn<String> notes = GeneratedColumn<String>(
    'notes',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    vehicleId,
    serviceDate,
    odometerReadingId,
    workshopName,
    complaint,
    notes,
    createdAt,
    updatedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'service_records';
  @override
  VerificationContext validateIntegrity(
    Insertable<ServiceRecord> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('vehicle_id')) {
      context.handle(
        _vehicleIdMeta,
        vehicleId.isAcceptableOrUnknown(data['vehicle_id']!, _vehicleIdMeta),
      );
    } else if (isInserting) {
      context.missing(_vehicleIdMeta);
    }
    if (data.containsKey('service_date')) {
      context.handle(
        _serviceDateMeta,
        serviceDate.isAcceptableOrUnknown(
          data['service_date']!,
          _serviceDateMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_serviceDateMeta);
    }
    if (data.containsKey('odometer_reading_id')) {
      context.handle(
        _odometerReadingIdMeta,
        odometerReadingId.isAcceptableOrUnknown(
          data['odometer_reading_id']!,
          _odometerReadingIdMeta,
        ),
      );
    }
    if (data.containsKey('workshop_name')) {
      context.handle(
        _workshopNameMeta,
        workshopName.isAcceptableOrUnknown(
          data['workshop_name']!,
          _workshopNameMeta,
        ),
      );
    }
    if (data.containsKey('complaint')) {
      context.handle(
        _complaintMeta,
        complaint.isAcceptableOrUnknown(data['complaint']!, _complaintMeta),
      );
    }
    if (data.containsKey('notes')) {
      context.handle(
        _notesMeta,
        notes.isAcceptableOrUnknown(data['notes']!, _notesMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  ServiceRecord map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return ServiceRecord(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      vehicleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}vehicle_id'],
      )!,
      serviceDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}service_date'],
      )!,
      odometerReadingId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}odometer_reading_id'],
      ),
      workshopName: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}workshop_name'],
      ),
      complaint: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}complaint'],
      ),
      notes: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}notes'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
    );
  }

  @override
  $ServiceRecordsTable createAlias(String alias) {
    return $ServiceRecordsTable(attachedDatabase, alias);
  }
}

class ServiceRecord extends DataClass implements Insertable<ServiceRecord> {
  final String id;
  final String vehicleId;
  final String serviceDate;
  final String? odometerReadingId;
  final String? workshopName;
  final String? complaint;
  final String? notes;
  final DateTime createdAt;
  final DateTime updatedAt;
  const ServiceRecord({
    required this.id,
    required this.vehicleId,
    required this.serviceDate,
    this.odometerReadingId,
    this.workshopName,
    this.complaint,
    this.notes,
    required this.createdAt,
    required this.updatedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['vehicle_id'] = Variable<String>(vehicleId);
    map['service_date'] = Variable<String>(serviceDate);
    if (!nullToAbsent || odometerReadingId != null) {
      map['odometer_reading_id'] = Variable<String>(odometerReadingId);
    }
    if (!nullToAbsent || workshopName != null) {
      map['workshop_name'] = Variable<String>(workshopName);
    }
    if (!nullToAbsent || complaint != null) {
      map['complaint'] = Variable<String>(complaint);
    }
    if (!nullToAbsent || notes != null) {
      map['notes'] = Variable<String>(notes);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    return map;
  }

  ServiceRecordsCompanion toCompanion(bool nullToAbsent) {
    return ServiceRecordsCompanion(
      id: Value(id),
      vehicleId: Value(vehicleId),
      serviceDate: Value(serviceDate),
      odometerReadingId: odometerReadingId == null && nullToAbsent
          ? const Value.absent()
          : Value(odometerReadingId),
      workshopName: workshopName == null && nullToAbsent
          ? const Value.absent()
          : Value(workshopName),
      complaint: complaint == null && nullToAbsent
          ? const Value.absent()
          : Value(complaint),
      notes: notes == null && nullToAbsent
          ? const Value.absent()
          : Value(notes),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
    );
  }

  factory ServiceRecord.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return ServiceRecord(
      id: serializer.fromJson<String>(json['id']),
      vehicleId: serializer.fromJson<String>(json['vehicleId']),
      serviceDate: serializer.fromJson<String>(json['serviceDate']),
      odometerReadingId: serializer.fromJson<String?>(
        json['odometerReadingId'],
      ),
      workshopName: serializer.fromJson<String?>(json['workshopName']),
      complaint: serializer.fromJson<String?>(json['complaint']),
      notes: serializer.fromJson<String?>(json['notes']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'vehicleId': serializer.toJson<String>(vehicleId),
      'serviceDate': serializer.toJson<String>(serviceDate),
      'odometerReadingId': serializer.toJson<String?>(odometerReadingId),
      'workshopName': serializer.toJson<String?>(workshopName),
      'complaint': serializer.toJson<String?>(complaint),
      'notes': serializer.toJson<String?>(notes),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
    };
  }

  ServiceRecord copyWith({
    String? id,
    String? vehicleId,
    String? serviceDate,
    Value<String?> odometerReadingId = const Value.absent(),
    Value<String?> workshopName = const Value.absent(),
    Value<String?> complaint = const Value.absent(),
    Value<String?> notes = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
  }) => ServiceRecord(
    id: id ?? this.id,
    vehicleId: vehicleId ?? this.vehicleId,
    serviceDate: serviceDate ?? this.serviceDate,
    odometerReadingId: odometerReadingId.present
        ? odometerReadingId.value
        : this.odometerReadingId,
    workshopName: workshopName.present ? workshopName.value : this.workshopName,
    complaint: complaint.present ? complaint.value : this.complaint,
    notes: notes.present ? notes.value : this.notes,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
  );
  ServiceRecord copyWithCompanion(ServiceRecordsCompanion data) {
    return ServiceRecord(
      id: data.id.present ? data.id.value : this.id,
      vehicleId: data.vehicleId.present ? data.vehicleId.value : this.vehicleId,
      serviceDate: data.serviceDate.present
          ? data.serviceDate.value
          : this.serviceDate,
      odometerReadingId: data.odometerReadingId.present
          ? data.odometerReadingId.value
          : this.odometerReadingId,
      workshopName: data.workshopName.present
          ? data.workshopName.value
          : this.workshopName,
      complaint: data.complaint.present ? data.complaint.value : this.complaint,
      notes: data.notes.present ? data.notes.value : this.notes,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('ServiceRecord(')
          ..write('id: $id, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('serviceDate: $serviceDate, ')
          ..write('odometerReadingId: $odometerReadingId, ')
          ..write('workshopName: $workshopName, ')
          ..write('complaint: $complaint, ')
          ..write('notes: $notes, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    vehicleId,
    serviceDate,
    odometerReadingId,
    workshopName,
    complaint,
    notes,
    createdAt,
    updatedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is ServiceRecord &&
          other.id == this.id &&
          other.vehicleId == this.vehicleId &&
          other.serviceDate == this.serviceDate &&
          other.odometerReadingId == this.odometerReadingId &&
          other.workshopName == this.workshopName &&
          other.complaint == this.complaint &&
          other.notes == this.notes &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt);
}

class ServiceRecordsCompanion extends UpdateCompanion<ServiceRecord> {
  final Value<String> id;
  final Value<String> vehicleId;
  final Value<String> serviceDate;
  final Value<String?> odometerReadingId;
  final Value<String?> workshopName;
  final Value<String?> complaint;
  final Value<String?> notes;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<int> rowid;
  const ServiceRecordsCompanion({
    this.id = const Value.absent(),
    this.vehicleId = const Value.absent(),
    this.serviceDate = const Value.absent(),
    this.odometerReadingId = const Value.absent(),
    this.workshopName = const Value.absent(),
    this.complaint = const Value.absent(),
    this.notes = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  ServiceRecordsCompanion.insert({
    required String id,
    required String vehicleId,
    required String serviceDate,
    this.odometerReadingId = const Value.absent(),
    this.workshopName = const Value.absent(),
    this.complaint = const Value.absent(),
    this.notes = const Value.absent(),
    required DateTime createdAt,
    required DateTime updatedAt,
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       vehicleId = Value(vehicleId),
       serviceDate = Value(serviceDate),
       createdAt = Value(createdAt),
       updatedAt = Value(updatedAt);
  static Insertable<ServiceRecord> custom({
    Expression<String>? id,
    Expression<String>? vehicleId,
    Expression<String>? serviceDate,
    Expression<String>? odometerReadingId,
    Expression<String>? workshopName,
    Expression<String>? complaint,
    Expression<String>? notes,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (vehicleId != null) 'vehicle_id': vehicleId,
      if (serviceDate != null) 'service_date': serviceDate,
      if (odometerReadingId != null) 'odometer_reading_id': odometerReadingId,
      if (workshopName != null) 'workshop_name': workshopName,
      if (complaint != null) 'complaint': complaint,
      if (notes != null) 'notes': notes,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  ServiceRecordsCompanion copyWith({
    Value<String>? id,
    Value<String>? vehicleId,
    Value<String>? serviceDate,
    Value<String?>? odometerReadingId,
    Value<String?>? workshopName,
    Value<String?>? complaint,
    Value<String?>? notes,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<int>? rowid,
  }) {
    return ServiceRecordsCompanion(
      id: id ?? this.id,
      vehicleId: vehicleId ?? this.vehicleId,
      serviceDate: serviceDate ?? this.serviceDate,
      odometerReadingId: odometerReadingId ?? this.odometerReadingId,
      workshopName: workshopName ?? this.workshopName,
      complaint: complaint ?? this.complaint,
      notes: notes ?? this.notes,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (vehicleId.present) {
      map['vehicle_id'] = Variable<String>(vehicleId.value);
    }
    if (serviceDate.present) {
      map['service_date'] = Variable<String>(serviceDate.value);
    }
    if (odometerReadingId.present) {
      map['odometer_reading_id'] = Variable<String>(odometerReadingId.value);
    }
    if (workshopName.present) {
      map['workshop_name'] = Variable<String>(workshopName.value);
    }
    if (complaint.present) {
      map['complaint'] = Variable<String>(complaint.value);
    }
    if (notes.present) {
      map['notes'] = Variable<String>(notes.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('ServiceRecordsCompanion(')
          ..write('id: $id, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('serviceDate: $serviceDate, ')
          ..write('odometerReadingId: $odometerReadingId, ')
          ..write('workshopName: $workshopName, ')
          ..write('complaint: $complaint, ')
          ..write('notes: $notes, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $MaintenanceEventsTable extends MaintenanceEvents
    with TableInfo<$MaintenanceEventsTable, MaintenanceEvent> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $MaintenanceEventsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _scheduleIdMeta = const VerificationMeta(
    'scheduleId',
  );
  @override
  late final GeneratedColumn<String> scheduleId = GeneratedColumn<String>(
    'schedule_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES maintenance_schedules (id)',
    ),
  );
  static const VerificationMeta _serviceRecordIdMeta = const VerificationMeta(
    'serviceRecordId',
  );
  @override
  late final GeneratedColumn<String> serviceRecordId = GeneratedColumn<String>(
    'service_record_id',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES service_records (id) ON DELETE CASCADE',
    ),
  );
  static const VerificationMeta _completedDateMeta = const VerificationMeta(
    'completedDate',
  );
  @override
  late final GeneratedColumn<String> completedDate = GeneratedColumn<String>(
    'completed_date',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _odometerReadingIdMeta = const VerificationMeta(
    'odometerReadingId',
  );
  @override
  late final GeneratedColumn<String> odometerReadingId =
      GeneratedColumn<String>(
        'odometer_reading_id',
        aliasedName,
        true,
        type: DriftSqlType.string,
        requiredDuringInsert: false,
        defaultConstraints: GeneratedColumn.constraintIsAlways(
          'REFERENCES odometer_readings (id)',
        ),
      );
  static const VerificationMeta _notesMeta = const VerificationMeta('notes');
  @override
  late final GeneratedColumn<String> notes = GeneratedColumn<String>(
    'notes',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    scheduleId,
    serviceRecordId,
    completedDate,
    odometerReadingId,
    notes,
    createdAt,
    updatedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'maintenance_events';
  @override
  VerificationContext validateIntegrity(
    Insertable<MaintenanceEvent> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('schedule_id')) {
      context.handle(
        _scheduleIdMeta,
        scheduleId.isAcceptableOrUnknown(data['schedule_id']!, _scheduleIdMeta),
      );
    } else if (isInserting) {
      context.missing(_scheduleIdMeta);
    }
    if (data.containsKey('service_record_id')) {
      context.handle(
        _serviceRecordIdMeta,
        serviceRecordId.isAcceptableOrUnknown(
          data['service_record_id']!,
          _serviceRecordIdMeta,
        ),
      );
    }
    if (data.containsKey('completed_date')) {
      context.handle(
        _completedDateMeta,
        completedDate.isAcceptableOrUnknown(
          data['completed_date']!,
          _completedDateMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_completedDateMeta);
    }
    if (data.containsKey('odometer_reading_id')) {
      context.handle(
        _odometerReadingIdMeta,
        odometerReadingId.isAcceptableOrUnknown(
          data['odometer_reading_id']!,
          _odometerReadingIdMeta,
        ),
      );
    }
    if (data.containsKey('notes')) {
      context.handle(
        _notesMeta,
        notes.isAcceptableOrUnknown(data['notes']!, _notesMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  List<Set<GeneratedColumn>> get uniqueKeys => [
    {scheduleId, serviceRecordId},
  ];
  @override
  MaintenanceEvent map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return MaintenanceEvent(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      scheduleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}schedule_id'],
      )!,
      serviceRecordId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}service_record_id'],
      ),
      completedDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}completed_date'],
      )!,
      odometerReadingId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}odometer_reading_id'],
      ),
      notes: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}notes'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
    );
  }

  @override
  $MaintenanceEventsTable createAlias(String alias) {
    return $MaintenanceEventsTable(attachedDatabase, alias);
  }
}

class MaintenanceEvent extends DataClass
    implements Insertable<MaintenanceEvent> {
  final String id;
  final String scheduleId;
  final String? serviceRecordId;
  final String completedDate;
  final String? odometerReadingId;
  final String? notes;
  final DateTime createdAt;
  final DateTime updatedAt;
  const MaintenanceEvent({
    required this.id,
    required this.scheduleId,
    this.serviceRecordId,
    required this.completedDate,
    this.odometerReadingId,
    this.notes,
    required this.createdAt,
    required this.updatedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['schedule_id'] = Variable<String>(scheduleId);
    if (!nullToAbsent || serviceRecordId != null) {
      map['service_record_id'] = Variable<String>(serviceRecordId);
    }
    map['completed_date'] = Variable<String>(completedDate);
    if (!nullToAbsent || odometerReadingId != null) {
      map['odometer_reading_id'] = Variable<String>(odometerReadingId);
    }
    if (!nullToAbsent || notes != null) {
      map['notes'] = Variable<String>(notes);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    return map;
  }

  MaintenanceEventsCompanion toCompanion(bool nullToAbsent) {
    return MaintenanceEventsCompanion(
      id: Value(id),
      scheduleId: Value(scheduleId),
      serviceRecordId: serviceRecordId == null && nullToAbsent
          ? const Value.absent()
          : Value(serviceRecordId),
      completedDate: Value(completedDate),
      odometerReadingId: odometerReadingId == null && nullToAbsent
          ? const Value.absent()
          : Value(odometerReadingId),
      notes: notes == null && nullToAbsent
          ? const Value.absent()
          : Value(notes),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
    );
  }

  factory MaintenanceEvent.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return MaintenanceEvent(
      id: serializer.fromJson<String>(json['id']),
      scheduleId: serializer.fromJson<String>(json['scheduleId']),
      serviceRecordId: serializer.fromJson<String?>(json['serviceRecordId']),
      completedDate: serializer.fromJson<String>(json['completedDate']),
      odometerReadingId: serializer.fromJson<String?>(
        json['odometerReadingId'],
      ),
      notes: serializer.fromJson<String?>(json['notes']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'scheduleId': serializer.toJson<String>(scheduleId),
      'serviceRecordId': serializer.toJson<String?>(serviceRecordId),
      'completedDate': serializer.toJson<String>(completedDate),
      'odometerReadingId': serializer.toJson<String?>(odometerReadingId),
      'notes': serializer.toJson<String?>(notes),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
    };
  }

  MaintenanceEvent copyWith({
    String? id,
    String? scheduleId,
    Value<String?> serviceRecordId = const Value.absent(),
    String? completedDate,
    Value<String?> odometerReadingId = const Value.absent(),
    Value<String?> notes = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
  }) => MaintenanceEvent(
    id: id ?? this.id,
    scheduleId: scheduleId ?? this.scheduleId,
    serviceRecordId: serviceRecordId.present
        ? serviceRecordId.value
        : this.serviceRecordId,
    completedDate: completedDate ?? this.completedDate,
    odometerReadingId: odometerReadingId.present
        ? odometerReadingId.value
        : this.odometerReadingId,
    notes: notes.present ? notes.value : this.notes,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
  );
  MaintenanceEvent copyWithCompanion(MaintenanceEventsCompanion data) {
    return MaintenanceEvent(
      id: data.id.present ? data.id.value : this.id,
      scheduleId: data.scheduleId.present
          ? data.scheduleId.value
          : this.scheduleId,
      serviceRecordId: data.serviceRecordId.present
          ? data.serviceRecordId.value
          : this.serviceRecordId,
      completedDate: data.completedDate.present
          ? data.completedDate.value
          : this.completedDate,
      odometerReadingId: data.odometerReadingId.present
          ? data.odometerReadingId.value
          : this.odometerReadingId,
      notes: data.notes.present ? data.notes.value : this.notes,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceEvent(')
          ..write('id: $id, ')
          ..write('scheduleId: $scheduleId, ')
          ..write('serviceRecordId: $serviceRecordId, ')
          ..write('completedDate: $completedDate, ')
          ..write('odometerReadingId: $odometerReadingId, ')
          ..write('notes: $notes, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    scheduleId,
    serviceRecordId,
    completedDate,
    odometerReadingId,
    notes,
    createdAt,
    updatedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is MaintenanceEvent &&
          other.id == this.id &&
          other.scheduleId == this.scheduleId &&
          other.serviceRecordId == this.serviceRecordId &&
          other.completedDate == this.completedDate &&
          other.odometerReadingId == this.odometerReadingId &&
          other.notes == this.notes &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt);
}

class MaintenanceEventsCompanion extends UpdateCompanion<MaintenanceEvent> {
  final Value<String> id;
  final Value<String> scheduleId;
  final Value<String?> serviceRecordId;
  final Value<String> completedDate;
  final Value<String?> odometerReadingId;
  final Value<String?> notes;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<int> rowid;
  const MaintenanceEventsCompanion({
    this.id = const Value.absent(),
    this.scheduleId = const Value.absent(),
    this.serviceRecordId = const Value.absent(),
    this.completedDate = const Value.absent(),
    this.odometerReadingId = const Value.absent(),
    this.notes = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  MaintenanceEventsCompanion.insert({
    required String id,
    required String scheduleId,
    this.serviceRecordId = const Value.absent(),
    required String completedDate,
    this.odometerReadingId = const Value.absent(),
    this.notes = const Value.absent(),
    required DateTime createdAt,
    required DateTime updatedAt,
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       scheduleId = Value(scheduleId),
       completedDate = Value(completedDate),
       createdAt = Value(createdAt),
       updatedAt = Value(updatedAt);
  static Insertable<MaintenanceEvent> custom({
    Expression<String>? id,
    Expression<String>? scheduleId,
    Expression<String>? serviceRecordId,
    Expression<String>? completedDate,
    Expression<String>? odometerReadingId,
    Expression<String>? notes,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (scheduleId != null) 'schedule_id': scheduleId,
      if (serviceRecordId != null) 'service_record_id': serviceRecordId,
      if (completedDate != null) 'completed_date': completedDate,
      if (odometerReadingId != null) 'odometer_reading_id': odometerReadingId,
      if (notes != null) 'notes': notes,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  MaintenanceEventsCompanion copyWith({
    Value<String>? id,
    Value<String>? scheduleId,
    Value<String?>? serviceRecordId,
    Value<String>? completedDate,
    Value<String?>? odometerReadingId,
    Value<String?>? notes,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<int>? rowid,
  }) {
    return MaintenanceEventsCompanion(
      id: id ?? this.id,
      scheduleId: scheduleId ?? this.scheduleId,
      serviceRecordId: serviceRecordId ?? this.serviceRecordId,
      completedDate: completedDate ?? this.completedDate,
      odometerReadingId: odometerReadingId ?? this.odometerReadingId,
      notes: notes ?? this.notes,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (scheduleId.present) {
      map['schedule_id'] = Variable<String>(scheduleId.value);
    }
    if (serviceRecordId.present) {
      map['service_record_id'] = Variable<String>(serviceRecordId.value);
    }
    if (completedDate.present) {
      map['completed_date'] = Variable<String>(completedDate.value);
    }
    if (odometerReadingId.present) {
      map['odometer_reading_id'] = Variable<String>(odometerReadingId.value);
    }
    if (notes.present) {
      map['notes'] = Variable<String>(notes.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceEventsCompanion(')
          ..write('id: $id, ')
          ..write('scheduleId: $scheduleId, ')
          ..write('serviceRecordId: $serviceRecordId, ')
          ..write('completedDate: $completedDate, ')
          ..write('odometerReadingId: $odometerReadingId, ')
          ..write('notes: $notes, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $MaintenanceAdjustmentsTable extends MaintenanceAdjustments
    with TableInfo<$MaintenanceAdjustmentsTable, MaintenanceAdjustment> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $MaintenanceAdjustmentsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _scheduleIdMeta = const VerificationMeta(
    'scheduleId',
  );
  @override
  late final GeneratedColumn<String> scheduleId = GeneratedColumn<String>(
    'schedule_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES maintenance_schedules (id) ON DELETE CASCADE',
    ),
  );
  static const VerificationMeta _baselineEventIdMeta = const VerificationMeta(
    'baselineEventId',
  );
  @override
  late final GeneratedColumn<String> baselineEventId = GeneratedColumn<String>(
    'baseline_event_id',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES maintenance_events (id) ON DELETE CASCADE',
    ),
  );
  static const VerificationMeta _originalDueDateMeta = const VerificationMeta(
    'originalDueDate',
  );
  @override
  late final GeneratedColumn<String> originalDueDate = GeneratedColumn<String>(
    'original_due_date',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _originalDueKmMeta = const VerificationMeta(
    'originalDueKm',
  );
  @override
  late final GeneratedColumn<int> originalDueKm = GeneratedColumn<int>(
    'original_due_km',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _adjustedDueDateMeta = const VerificationMeta(
    'adjustedDueDate',
  );
  @override
  late final GeneratedColumn<String> adjustedDueDate = GeneratedColumn<String>(
    'adjusted_due_date',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _adjustedDueKmMeta = const VerificationMeta(
    'adjustedDueKm',
  );
  @override
  late final GeneratedColumn<int> adjustedDueKm = GeneratedColumn<int>(
    'adjusted_due_km',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _reasonMeta = const VerificationMeta('reason');
  @override
  late final GeneratedColumn<String> reason = GeneratedColumn<String>(
    'reason',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    scheduleId,
    baselineEventId,
    originalDueDate,
    originalDueKm,
    adjustedDueDate,
    adjustedDueKm,
    reason,
    createdAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'maintenance_adjustments';
  @override
  VerificationContext validateIntegrity(
    Insertable<MaintenanceAdjustment> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('schedule_id')) {
      context.handle(
        _scheduleIdMeta,
        scheduleId.isAcceptableOrUnknown(data['schedule_id']!, _scheduleIdMeta),
      );
    } else if (isInserting) {
      context.missing(_scheduleIdMeta);
    }
    if (data.containsKey('baseline_event_id')) {
      context.handle(
        _baselineEventIdMeta,
        baselineEventId.isAcceptableOrUnknown(
          data['baseline_event_id']!,
          _baselineEventIdMeta,
        ),
      );
    }
    if (data.containsKey('original_due_date')) {
      context.handle(
        _originalDueDateMeta,
        originalDueDate.isAcceptableOrUnknown(
          data['original_due_date']!,
          _originalDueDateMeta,
        ),
      );
    }
    if (data.containsKey('original_due_km')) {
      context.handle(
        _originalDueKmMeta,
        originalDueKm.isAcceptableOrUnknown(
          data['original_due_km']!,
          _originalDueKmMeta,
        ),
      );
    }
    if (data.containsKey('adjusted_due_date')) {
      context.handle(
        _adjustedDueDateMeta,
        adjustedDueDate.isAcceptableOrUnknown(
          data['adjusted_due_date']!,
          _adjustedDueDateMeta,
        ),
      );
    }
    if (data.containsKey('adjusted_due_km')) {
      context.handle(
        _adjustedDueKmMeta,
        adjustedDueKm.isAcceptableOrUnknown(
          data['adjusted_due_km']!,
          _adjustedDueKmMeta,
        ),
      );
    }
    if (data.containsKey('reason')) {
      context.handle(
        _reasonMeta,
        reason.isAcceptableOrUnknown(data['reason']!, _reasonMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {scheduleId};
  @override
  MaintenanceAdjustment map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return MaintenanceAdjustment(
      scheduleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}schedule_id'],
      )!,
      baselineEventId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}baseline_event_id'],
      ),
      originalDueDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}original_due_date'],
      ),
      originalDueKm: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}original_due_km'],
      ),
      adjustedDueDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}adjusted_due_date'],
      ),
      adjustedDueKm: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}adjusted_due_km'],
      ),
      reason: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}reason'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
    );
  }

  @override
  $MaintenanceAdjustmentsTable createAlias(String alias) {
    return $MaintenanceAdjustmentsTable(attachedDatabase, alias);
  }
}

class MaintenanceAdjustment extends DataClass
    implements Insertable<MaintenanceAdjustment> {
  final String scheduleId;
  final String? baselineEventId;
  final String? originalDueDate;
  final int? originalDueKm;
  final String? adjustedDueDate;
  final int? adjustedDueKm;
  final String? reason;
  final DateTime createdAt;
  const MaintenanceAdjustment({
    required this.scheduleId,
    this.baselineEventId,
    this.originalDueDate,
    this.originalDueKm,
    this.adjustedDueDate,
    this.adjustedDueKm,
    this.reason,
    required this.createdAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['schedule_id'] = Variable<String>(scheduleId);
    if (!nullToAbsent || baselineEventId != null) {
      map['baseline_event_id'] = Variable<String>(baselineEventId);
    }
    if (!nullToAbsent || originalDueDate != null) {
      map['original_due_date'] = Variable<String>(originalDueDate);
    }
    if (!nullToAbsent || originalDueKm != null) {
      map['original_due_km'] = Variable<int>(originalDueKm);
    }
    if (!nullToAbsent || adjustedDueDate != null) {
      map['adjusted_due_date'] = Variable<String>(adjustedDueDate);
    }
    if (!nullToAbsent || adjustedDueKm != null) {
      map['adjusted_due_km'] = Variable<int>(adjustedDueKm);
    }
    if (!nullToAbsent || reason != null) {
      map['reason'] = Variable<String>(reason);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    return map;
  }

  MaintenanceAdjustmentsCompanion toCompanion(bool nullToAbsent) {
    return MaintenanceAdjustmentsCompanion(
      scheduleId: Value(scheduleId),
      baselineEventId: baselineEventId == null && nullToAbsent
          ? const Value.absent()
          : Value(baselineEventId),
      originalDueDate: originalDueDate == null && nullToAbsent
          ? const Value.absent()
          : Value(originalDueDate),
      originalDueKm: originalDueKm == null && nullToAbsent
          ? const Value.absent()
          : Value(originalDueKm),
      adjustedDueDate: adjustedDueDate == null && nullToAbsent
          ? const Value.absent()
          : Value(adjustedDueDate),
      adjustedDueKm: adjustedDueKm == null && nullToAbsent
          ? const Value.absent()
          : Value(adjustedDueKm),
      reason: reason == null && nullToAbsent
          ? const Value.absent()
          : Value(reason),
      createdAt: Value(createdAt),
    );
  }

  factory MaintenanceAdjustment.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return MaintenanceAdjustment(
      scheduleId: serializer.fromJson<String>(json['scheduleId']),
      baselineEventId: serializer.fromJson<String?>(json['baselineEventId']),
      originalDueDate: serializer.fromJson<String?>(json['originalDueDate']),
      originalDueKm: serializer.fromJson<int?>(json['originalDueKm']),
      adjustedDueDate: serializer.fromJson<String?>(json['adjustedDueDate']),
      adjustedDueKm: serializer.fromJson<int?>(json['adjustedDueKm']),
      reason: serializer.fromJson<String?>(json['reason']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'scheduleId': serializer.toJson<String>(scheduleId),
      'baselineEventId': serializer.toJson<String?>(baselineEventId),
      'originalDueDate': serializer.toJson<String?>(originalDueDate),
      'originalDueKm': serializer.toJson<int?>(originalDueKm),
      'adjustedDueDate': serializer.toJson<String?>(adjustedDueDate),
      'adjustedDueKm': serializer.toJson<int?>(adjustedDueKm),
      'reason': serializer.toJson<String?>(reason),
      'createdAt': serializer.toJson<DateTime>(createdAt),
    };
  }

  MaintenanceAdjustment copyWith({
    String? scheduleId,
    Value<String?> baselineEventId = const Value.absent(),
    Value<String?> originalDueDate = const Value.absent(),
    Value<int?> originalDueKm = const Value.absent(),
    Value<String?> adjustedDueDate = const Value.absent(),
    Value<int?> adjustedDueKm = const Value.absent(),
    Value<String?> reason = const Value.absent(),
    DateTime? createdAt,
  }) => MaintenanceAdjustment(
    scheduleId: scheduleId ?? this.scheduleId,
    baselineEventId: baselineEventId.present
        ? baselineEventId.value
        : this.baselineEventId,
    originalDueDate: originalDueDate.present
        ? originalDueDate.value
        : this.originalDueDate,
    originalDueKm: originalDueKm.present
        ? originalDueKm.value
        : this.originalDueKm,
    adjustedDueDate: adjustedDueDate.present
        ? adjustedDueDate.value
        : this.adjustedDueDate,
    adjustedDueKm: adjustedDueKm.present
        ? adjustedDueKm.value
        : this.adjustedDueKm,
    reason: reason.present ? reason.value : this.reason,
    createdAt: createdAt ?? this.createdAt,
  );
  MaintenanceAdjustment copyWithCompanion(
    MaintenanceAdjustmentsCompanion data,
  ) {
    return MaintenanceAdjustment(
      scheduleId: data.scheduleId.present
          ? data.scheduleId.value
          : this.scheduleId,
      baselineEventId: data.baselineEventId.present
          ? data.baselineEventId.value
          : this.baselineEventId,
      originalDueDate: data.originalDueDate.present
          ? data.originalDueDate.value
          : this.originalDueDate,
      originalDueKm: data.originalDueKm.present
          ? data.originalDueKm.value
          : this.originalDueKm,
      adjustedDueDate: data.adjustedDueDate.present
          ? data.adjustedDueDate.value
          : this.adjustedDueDate,
      adjustedDueKm: data.adjustedDueKm.present
          ? data.adjustedDueKm.value
          : this.adjustedDueKm,
      reason: data.reason.present ? data.reason.value : this.reason,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceAdjustment(')
          ..write('scheduleId: $scheduleId, ')
          ..write('baselineEventId: $baselineEventId, ')
          ..write('originalDueDate: $originalDueDate, ')
          ..write('originalDueKm: $originalDueKm, ')
          ..write('adjustedDueDate: $adjustedDueDate, ')
          ..write('adjustedDueKm: $adjustedDueKm, ')
          ..write('reason: $reason, ')
          ..write('createdAt: $createdAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    scheduleId,
    baselineEventId,
    originalDueDate,
    originalDueKm,
    adjustedDueDate,
    adjustedDueKm,
    reason,
    createdAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is MaintenanceAdjustment &&
          other.scheduleId == this.scheduleId &&
          other.baselineEventId == this.baselineEventId &&
          other.originalDueDate == this.originalDueDate &&
          other.originalDueKm == this.originalDueKm &&
          other.adjustedDueDate == this.adjustedDueDate &&
          other.adjustedDueKm == this.adjustedDueKm &&
          other.reason == this.reason &&
          other.createdAt == this.createdAt);
}

class MaintenanceAdjustmentsCompanion
    extends UpdateCompanion<MaintenanceAdjustment> {
  final Value<String> scheduleId;
  final Value<String?> baselineEventId;
  final Value<String?> originalDueDate;
  final Value<int?> originalDueKm;
  final Value<String?> adjustedDueDate;
  final Value<int?> adjustedDueKm;
  final Value<String?> reason;
  final Value<DateTime> createdAt;
  final Value<int> rowid;
  const MaintenanceAdjustmentsCompanion({
    this.scheduleId = const Value.absent(),
    this.baselineEventId = const Value.absent(),
    this.originalDueDate = const Value.absent(),
    this.originalDueKm = const Value.absent(),
    this.adjustedDueDate = const Value.absent(),
    this.adjustedDueKm = const Value.absent(),
    this.reason = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  MaintenanceAdjustmentsCompanion.insert({
    required String scheduleId,
    this.baselineEventId = const Value.absent(),
    this.originalDueDate = const Value.absent(),
    this.originalDueKm = const Value.absent(),
    this.adjustedDueDate = const Value.absent(),
    this.adjustedDueKm = const Value.absent(),
    this.reason = const Value.absent(),
    required DateTime createdAt,
    this.rowid = const Value.absent(),
  }) : scheduleId = Value(scheduleId),
       createdAt = Value(createdAt);
  static Insertable<MaintenanceAdjustment> custom({
    Expression<String>? scheduleId,
    Expression<String>? baselineEventId,
    Expression<String>? originalDueDate,
    Expression<int>? originalDueKm,
    Expression<String>? adjustedDueDate,
    Expression<int>? adjustedDueKm,
    Expression<String>? reason,
    Expression<DateTime>? createdAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (scheduleId != null) 'schedule_id': scheduleId,
      if (baselineEventId != null) 'baseline_event_id': baselineEventId,
      if (originalDueDate != null) 'original_due_date': originalDueDate,
      if (originalDueKm != null) 'original_due_km': originalDueKm,
      if (adjustedDueDate != null) 'adjusted_due_date': adjustedDueDate,
      if (adjustedDueKm != null) 'adjusted_due_km': adjustedDueKm,
      if (reason != null) 'reason': reason,
      if (createdAt != null) 'created_at': createdAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  MaintenanceAdjustmentsCompanion copyWith({
    Value<String>? scheduleId,
    Value<String?>? baselineEventId,
    Value<String?>? originalDueDate,
    Value<int?>? originalDueKm,
    Value<String?>? adjustedDueDate,
    Value<int?>? adjustedDueKm,
    Value<String?>? reason,
    Value<DateTime>? createdAt,
    Value<int>? rowid,
  }) {
    return MaintenanceAdjustmentsCompanion(
      scheduleId: scheduleId ?? this.scheduleId,
      baselineEventId: baselineEventId ?? this.baselineEventId,
      originalDueDate: originalDueDate ?? this.originalDueDate,
      originalDueKm: originalDueKm ?? this.originalDueKm,
      adjustedDueDate: adjustedDueDate ?? this.adjustedDueDate,
      adjustedDueKm: adjustedDueKm ?? this.adjustedDueKm,
      reason: reason ?? this.reason,
      createdAt: createdAt ?? this.createdAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (scheduleId.present) {
      map['schedule_id'] = Variable<String>(scheduleId.value);
    }
    if (baselineEventId.present) {
      map['baseline_event_id'] = Variable<String>(baselineEventId.value);
    }
    if (originalDueDate.present) {
      map['original_due_date'] = Variable<String>(originalDueDate.value);
    }
    if (originalDueKm.present) {
      map['original_due_km'] = Variable<int>(originalDueKm.value);
    }
    if (adjustedDueDate.present) {
      map['adjusted_due_date'] = Variable<String>(adjustedDueDate.value);
    }
    if (adjustedDueKm.present) {
      map['adjusted_due_km'] = Variable<int>(adjustedDueKm.value);
    }
    if (reason.present) {
      map['reason'] = Variable<String>(reason.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceAdjustmentsCompanion(')
          ..write('scheduleId: $scheduleId, ')
          ..write('baselineEventId: $baselineEventId, ')
          ..write('originalDueDate: $originalDueDate, ')
          ..write('originalDueKm: $originalDueKm, ')
          ..write('adjustedDueDate: $adjustedDueDate, ')
          ..write('adjustedDueKm: $adjustedDueKm, ')
          ..write('reason: $reason, ')
          ..write('createdAt: $createdAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $MaintenanceSnoozesTable extends MaintenanceSnoozes
    with TableInfo<$MaintenanceSnoozesTable, MaintenanceSnooze> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $MaintenanceSnoozesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _scheduleIdMeta = const VerificationMeta(
    'scheduleId',
  );
  @override
  late final GeneratedColumn<String> scheduleId = GeneratedColumn<String>(
    'schedule_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES maintenance_schedules (id) ON DELETE CASCADE',
    ),
  );
  static const VerificationMeta _baselineEventIdMeta = const VerificationMeta(
    'baselineEventId',
  );
  @override
  late final GeneratedColumn<String> baselineEventId = GeneratedColumn<String>(
    'baseline_event_id',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES maintenance_events (id) ON DELETE CASCADE',
    ),
  );
  static const VerificationMeta _snoozedUntilMeta = const VerificationMeta(
    'snoozedUntil',
  );
  @override
  late final GeneratedColumn<DateTime> snoozedUntil = GeneratedColumn<DateTime>(
    'snoozed_until',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    scheduleId,
    baselineEventId,
    snoozedUntil,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'maintenance_snoozes';
  @override
  VerificationContext validateIntegrity(
    Insertable<MaintenanceSnooze> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('schedule_id')) {
      context.handle(
        _scheduleIdMeta,
        scheduleId.isAcceptableOrUnknown(data['schedule_id']!, _scheduleIdMeta),
      );
    } else if (isInserting) {
      context.missing(_scheduleIdMeta);
    }
    if (data.containsKey('baseline_event_id')) {
      context.handle(
        _baselineEventIdMeta,
        baselineEventId.isAcceptableOrUnknown(
          data['baseline_event_id']!,
          _baselineEventIdMeta,
        ),
      );
    }
    if (data.containsKey('snoozed_until')) {
      context.handle(
        _snoozedUntilMeta,
        snoozedUntil.isAcceptableOrUnknown(
          data['snoozed_until']!,
          _snoozedUntilMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_snoozedUntilMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {scheduleId};
  @override
  MaintenanceSnooze map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return MaintenanceSnooze(
      scheduleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}schedule_id'],
      )!,
      baselineEventId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}baseline_event_id'],
      ),
      snoozedUntil: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}snoozed_until'],
      )!,
    );
  }

  @override
  $MaintenanceSnoozesTable createAlias(String alias) {
    return $MaintenanceSnoozesTable(attachedDatabase, alias);
  }
}

class MaintenanceSnooze extends DataClass
    implements Insertable<MaintenanceSnooze> {
  final String scheduleId;
  final String? baselineEventId;
  final DateTime snoozedUntil;
  const MaintenanceSnooze({
    required this.scheduleId,
    this.baselineEventId,
    required this.snoozedUntil,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['schedule_id'] = Variable<String>(scheduleId);
    if (!nullToAbsent || baselineEventId != null) {
      map['baseline_event_id'] = Variable<String>(baselineEventId);
    }
    map['snoozed_until'] = Variable<DateTime>(snoozedUntil);
    return map;
  }

  MaintenanceSnoozesCompanion toCompanion(bool nullToAbsent) {
    return MaintenanceSnoozesCompanion(
      scheduleId: Value(scheduleId),
      baselineEventId: baselineEventId == null && nullToAbsent
          ? const Value.absent()
          : Value(baselineEventId),
      snoozedUntil: Value(snoozedUntil),
    );
  }

  factory MaintenanceSnooze.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return MaintenanceSnooze(
      scheduleId: serializer.fromJson<String>(json['scheduleId']),
      baselineEventId: serializer.fromJson<String?>(json['baselineEventId']),
      snoozedUntil: serializer.fromJson<DateTime>(json['snoozedUntil']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'scheduleId': serializer.toJson<String>(scheduleId),
      'baselineEventId': serializer.toJson<String?>(baselineEventId),
      'snoozedUntil': serializer.toJson<DateTime>(snoozedUntil),
    };
  }

  MaintenanceSnooze copyWith({
    String? scheduleId,
    Value<String?> baselineEventId = const Value.absent(),
    DateTime? snoozedUntil,
  }) => MaintenanceSnooze(
    scheduleId: scheduleId ?? this.scheduleId,
    baselineEventId: baselineEventId.present
        ? baselineEventId.value
        : this.baselineEventId,
    snoozedUntil: snoozedUntil ?? this.snoozedUntil,
  );
  MaintenanceSnooze copyWithCompanion(MaintenanceSnoozesCompanion data) {
    return MaintenanceSnooze(
      scheduleId: data.scheduleId.present
          ? data.scheduleId.value
          : this.scheduleId,
      baselineEventId: data.baselineEventId.present
          ? data.baselineEventId.value
          : this.baselineEventId,
      snoozedUntil: data.snoozedUntil.present
          ? data.snoozedUntil.value
          : this.snoozedUntil,
    );
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceSnooze(')
          ..write('scheduleId: $scheduleId, ')
          ..write('baselineEventId: $baselineEventId, ')
          ..write('snoozedUntil: $snoozedUntil')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(scheduleId, baselineEventId, snoozedUntil);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is MaintenanceSnooze &&
          other.scheduleId == this.scheduleId &&
          other.baselineEventId == this.baselineEventId &&
          other.snoozedUntil == this.snoozedUntil);
}

class MaintenanceSnoozesCompanion extends UpdateCompanion<MaintenanceSnooze> {
  final Value<String> scheduleId;
  final Value<String?> baselineEventId;
  final Value<DateTime> snoozedUntil;
  final Value<int> rowid;
  const MaintenanceSnoozesCompanion({
    this.scheduleId = const Value.absent(),
    this.baselineEventId = const Value.absent(),
    this.snoozedUntil = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  MaintenanceSnoozesCompanion.insert({
    required String scheduleId,
    this.baselineEventId = const Value.absent(),
    required DateTime snoozedUntil,
    this.rowid = const Value.absent(),
  }) : scheduleId = Value(scheduleId),
       snoozedUntil = Value(snoozedUntil);
  static Insertable<MaintenanceSnooze> custom({
    Expression<String>? scheduleId,
    Expression<String>? baselineEventId,
    Expression<DateTime>? snoozedUntil,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (scheduleId != null) 'schedule_id': scheduleId,
      if (baselineEventId != null) 'baseline_event_id': baselineEventId,
      if (snoozedUntil != null) 'snoozed_until': snoozedUntil,
      if (rowid != null) 'rowid': rowid,
    });
  }

  MaintenanceSnoozesCompanion copyWith({
    Value<String>? scheduleId,
    Value<String?>? baselineEventId,
    Value<DateTime>? snoozedUntil,
    Value<int>? rowid,
  }) {
    return MaintenanceSnoozesCompanion(
      scheduleId: scheduleId ?? this.scheduleId,
      baselineEventId: baselineEventId ?? this.baselineEventId,
      snoozedUntil: snoozedUntil ?? this.snoozedUntil,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (scheduleId.present) {
      map['schedule_id'] = Variable<String>(scheduleId.value);
    }
    if (baselineEventId.present) {
      map['baseline_event_id'] = Variable<String>(baselineEventId.value);
    }
    if (snoozedUntil.present) {
      map['snoozed_until'] = Variable<DateTime>(snoozedUntil.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('MaintenanceSnoozesCompanion(')
          ..write('scheduleId: $scheduleId, ')
          ..write('baselineEventId: $baselineEventId, ')
          ..write('snoozedUntil: $snoozedUntil, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $SparePartsTable extends SpareParts
    with TableInfo<$SparePartsTable, SparePart> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $SparePartsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _nameMeta = const VerificationMeta('name');
  @override
  late final GeneratedColumn<String> name = GeneratedColumn<String>(
    'name',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _brandMeta = const VerificationMeta('brand');
  @override
  late final GeneratedColumn<String> brand = GeneratedColumn<String>(
    'brand',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _partNumberMeta = const VerificationMeta(
    'partNumber',
  );
  @override
  late final GeneratedColumn<String> partNumber = GeneratedColumn<String>(
    'part_number',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _alternativesMeta = const VerificationMeta(
    'alternatives',
  );
  @override
  late final GeneratedColumn<String> alternatives = GeneratedColumn<String>(
    'alternatives',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _lastPriceMeta = const VerificationMeta(
    'lastPrice',
  );
  @override
  late final GeneratedColumn<int> lastPrice = GeneratedColumn<int>(
    'last_price',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _supplierMeta = const VerificationMeta(
    'supplier',
  );
  @override
  late final GeneratedColumn<String> supplier = GeneratedColumn<String>(
    'supplier',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _notesMeta = const VerificationMeta('notes');
  @override
  late final GeneratedColumn<String> notes = GeneratedColumn<String>(
    'notes',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    name,
    brand,
    partNumber,
    alternatives,
    lastPrice,
    supplier,
    notes,
    createdAt,
    updatedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'spare_parts';
  @override
  VerificationContext validateIntegrity(
    Insertable<SparePart> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('name')) {
      context.handle(
        _nameMeta,
        name.isAcceptableOrUnknown(data['name']!, _nameMeta),
      );
    } else if (isInserting) {
      context.missing(_nameMeta);
    }
    if (data.containsKey('brand')) {
      context.handle(
        _brandMeta,
        brand.isAcceptableOrUnknown(data['brand']!, _brandMeta),
      );
    }
    if (data.containsKey('part_number')) {
      context.handle(
        _partNumberMeta,
        partNumber.isAcceptableOrUnknown(data['part_number']!, _partNumberMeta),
      );
    }
    if (data.containsKey('alternatives')) {
      context.handle(
        _alternativesMeta,
        alternatives.isAcceptableOrUnknown(
          data['alternatives']!,
          _alternativesMeta,
        ),
      );
    }
    if (data.containsKey('last_price')) {
      context.handle(
        _lastPriceMeta,
        lastPrice.isAcceptableOrUnknown(data['last_price']!, _lastPriceMeta),
      );
    }
    if (data.containsKey('supplier')) {
      context.handle(
        _supplierMeta,
        supplier.isAcceptableOrUnknown(data['supplier']!, _supplierMeta),
      );
    }
    if (data.containsKey('notes')) {
      context.handle(
        _notesMeta,
        notes.isAcceptableOrUnknown(data['notes']!, _notesMeta),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  SparePart map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return SparePart(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      name: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}name'],
      )!,
      brand: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}brand'],
      ),
      partNumber: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}part_number'],
      ),
      alternatives: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}alternatives'],
      ),
      lastPrice: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}last_price'],
      ),
      supplier: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}supplier'],
      ),
      notes: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}notes'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
    );
  }

  @override
  $SparePartsTable createAlias(String alias) {
    return $SparePartsTable(attachedDatabase, alias);
  }
}

class SparePart extends DataClass implements Insertable<SparePart> {
  final String id;
  final String name;
  final String? brand;
  final String? partNumber;
  final String? alternatives;
  final int? lastPrice;
  final String? supplier;
  final String? notes;
  final DateTime createdAt;
  final DateTime updatedAt;
  const SparePart({
    required this.id,
    required this.name,
    this.brand,
    this.partNumber,
    this.alternatives,
    this.lastPrice,
    this.supplier,
    this.notes,
    required this.createdAt,
    required this.updatedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['name'] = Variable<String>(name);
    if (!nullToAbsent || brand != null) {
      map['brand'] = Variable<String>(brand);
    }
    if (!nullToAbsent || partNumber != null) {
      map['part_number'] = Variable<String>(partNumber);
    }
    if (!nullToAbsent || alternatives != null) {
      map['alternatives'] = Variable<String>(alternatives);
    }
    if (!nullToAbsent || lastPrice != null) {
      map['last_price'] = Variable<int>(lastPrice);
    }
    if (!nullToAbsent || supplier != null) {
      map['supplier'] = Variable<String>(supplier);
    }
    if (!nullToAbsent || notes != null) {
      map['notes'] = Variable<String>(notes);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    return map;
  }

  SparePartsCompanion toCompanion(bool nullToAbsent) {
    return SparePartsCompanion(
      id: Value(id),
      name: Value(name),
      brand: brand == null && nullToAbsent
          ? const Value.absent()
          : Value(brand),
      partNumber: partNumber == null && nullToAbsent
          ? const Value.absent()
          : Value(partNumber),
      alternatives: alternatives == null && nullToAbsent
          ? const Value.absent()
          : Value(alternatives),
      lastPrice: lastPrice == null && nullToAbsent
          ? const Value.absent()
          : Value(lastPrice),
      supplier: supplier == null && nullToAbsent
          ? const Value.absent()
          : Value(supplier),
      notes: notes == null && nullToAbsent
          ? const Value.absent()
          : Value(notes),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
    );
  }

  factory SparePart.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return SparePart(
      id: serializer.fromJson<String>(json['id']),
      name: serializer.fromJson<String>(json['name']),
      brand: serializer.fromJson<String?>(json['brand']),
      partNumber: serializer.fromJson<String?>(json['partNumber']),
      alternatives: serializer.fromJson<String?>(json['alternatives']),
      lastPrice: serializer.fromJson<int?>(json['lastPrice']),
      supplier: serializer.fromJson<String?>(json['supplier']),
      notes: serializer.fromJson<String?>(json['notes']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'name': serializer.toJson<String>(name),
      'brand': serializer.toJson<String?>(brand),
      'partNumber': serializer.toJson<String?>(partNumber),
      'alternatives': serializer.toJson<String?>(alternatives),
      'lastPrice': serializer.toJson<int?>(lastPrice),
      'supplier': serializer.toJson<String?>(supplier),
      'notes': serializer.toJson<String?>(notes),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
    };
  }

  SparePart copyWith({
    String? id,
    String? name,
    Value<String?> brand = const Value.absent(),
    Value<String?> partNumber = const Value.absent(),
    Value<String?> alternatives = const Value.absent(),
    Value<int?> lastPrice = const Value.absent(),
    Value<String?> supplier = const Value.absent(),
    Value<String?> notes = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
  }) => SparePart(
    id: id ?? this.id,
    name: name ?? this.name,
    brand: brand.present ? brand.value : this.brand,
    partNumber: partNumber.present ? partNumber.value : this.partNumber,
    alternatives: alternatives.present ? alternatives.value : this.alternatives,
    lastPrice: lastPrice.present ? lastPrice.value : this.lastPrice,
    supplier: supplier.present ? supplier.value : this.supplier,
    notes: notes.present ? notes.value : this.notes,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
  );
  SparePart copyWithCompanion(SparePartsCompanion data) {
    return SparePart(
      id: data.id.present ? data.id.value : this.id,
      name: data.name.present ? data.name.value : this.name,
      brand: data.brand.present ? data.brand.value : this.brand,
      partNumber: data.partNumber.present
          ? data.partNumber.value
          : this.partNumber,
      alternatives: data.alternatives.present
          ? data.alternatives.value
          : this.alternatives,
      lastPrice: data.lastPrice.present ? data.lastPrice.value : this.lastPrice,
      supplier: data.supplier.present ? data.supplier.value : this.supplier,
      notes: data.notes.present ? data.notes.value : this.notes,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('SparePart(')
          ..write('id: $id, ')
          ..write('name: $name, ')
          ..write('brand: $brand, ')
          ..write('partNumber: $partNumber, ')
          ..write('alternatives: $alternatives, ')
          ..write('lastPrice: $lastPrice, ')
          ..write('supplier: $supplier, ')
          ..write('notes: $notes, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    name,
    brand,
    partNumber,
    alternatives,
    lastPrice,
    supplier,
    notes,
    createdAt,
    updatedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is SparePart &&
          other.id == this.id &&
          other.name == this.name &&
          other.brand == this.brand &&
          other.partNumber == this.partNumber &&
          other.alternatives == this.alternatives &&
          other.lastPrice == this.lastPrice &&
          other.supplier == this.supplier &&
          other.notes == this.notes &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt);
}

class SparePartsCompanion extends UpdateCompanion<SparePart> {
  final Value<String> id;
  final Value<String> name;
  final Value<String?> brand;
  final Value<String?> partNumber;
  final Value<String?> alternatives;
  final Value<int?> lastPrice;
  final Value<String?> supplier;
  final Value<String?> notes;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<int> rowid;
  const SparePartsCompanion({
    this.id = const Value.absent(),
    this.name = const Value.absent(),
    this.brand = const Value.absent(),
    this.partNumber = const Value.absent(),
    this.alternatives = const Value.absent(),
    this.lastPrice = const Value.absent(),
    this.supplier = const Value.absent(),
    this.notes = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  SparePartsCompanion.insert({
    required String id,
    required String name,
    this.brand = const Value.absent(),
    this.partNumber = const Value.absent(),
    this.alternatives = const Value.absent(),
    this.lastPrice = const Value.absent(),
    this.supplier = const Value.absent(),
    this.notes = const Value.absent(),
    required DateTime createdAt,
    required DateTime updatedAt,
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       name = Value(name),
       createdAt = Value(createdAt),
       updatedAt = Value(updatedAt);
  static Insertable<SparePart> custom({
    Expression<String>? id,
    Expression<String>? name,
    Expression<String>? brand,
    Expression<String>? partNumber,
    Expression<String>? alternatives,
    Expression<int>? lastPrice,
    Expression<String>? supplier,
    Expression<String>? notes,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (name != null) 'name': name,
      if (brand != null) 'brand': brand,
      if (partNumber != null) 'part_number': partNumber,
      if (alternatives != null) 'alternatives': alternatives,
      if (lastPrice != null) 'last_price': lastPrice,
      if (supplier != null) 'supplier': supplier,
      if (notes != null) 'notes': notes,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  SparePartsCompanion copyWith({
    Value<String>? id,
    Value<String>? name,
    Value<String?>? brand,
    Value<String?>? partNumber,
    Value<String?>? alternatives,
    Value<int?>? lastPrice,
    Value<String?>? supplier,
    Value<String?>? notes,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<int>? rowid,
  }) {
    return SparePartsCompanion(
      id: id ?? this.id,
      name: name ?? this.name,
      brand: brand ?? this.brand,
      partNumber: partNumber ?? this.partNumber,
      alternatives: alternatives ?? this.alternatives,
      lastPrice: lastPrice ?? this.lastPrice,
      supplier: supplier ?? this.supplier,
      notes: notes ?? this.notes,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (name.present) {
      map['name'] = Variable<String>(name.value);
    }
    if (brand.present) {
      map['brand'] = Variable<String>(brand.value);
    }
    if (partNumber.present) {
      map['part_number'] = Variable<String>(partNumber.value);
    }
    if (alternatives.present) {
      map['alternatives'] = Variable<String>(alternatives.value);
    }
    if (lastPrice.present) {
      map['last_price'] = Variable<int>(lastPrice.value);
    }
    if (supplier.present) {
      map['supplier'] = Variable<String>(supplier.value);
    }
    if (notes.present) {
      map['notes'] = Variable<String>(notes.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('SparePartsCompanion(')
          ..write('id: $id, ')
          ..write('name: $name, ')
          ..write('brand: $brand, ')
          ..write('partNumber: $partNumber, ')
          ..write('alternatives: $alternatives, ')
          ..write('lastPrice: $lastPrice, ')
          ..write('supplier: $supplier, ')
          ..write('notes: $notes, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $PartCompatibilitiesTable extends PartCompatibilities
    with TableInfo<$PartCompatibilitiesTable, PartCompatibility> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $PartCompatibilitiesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _sparePartIdMeta = const VerificationMeta(
    'sparePartId',
  );
  @override
  late final GeneratedColumn<String> sparePartId = GeneratedColumn<String>(
    'spare_part_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES spare_parts (id) ON DELETE CASCADE',
    ),
  );
  static const VerificationMeta _vehicleIdMeta = const VerificationMeta(
    'vehicleId',
  );
  @override
  late final GeneratedColumn<String> vehicleId = GeneratedColumn<String>(
    'vehicle_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES vehicles (id)',
    ),
  );
  static const VerificationMeta _notesMeta = const VerificationMeta('notes');
  @override
  late final GeneratedColumn<String> notes = GeneratedColumn<String>(
    'notes',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [sparePartId, vehicleId, notes];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'part_compatibilities';
  @override
  VerificationContext validateIntegrity(
    Insertable<PartCompatibility> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('spare_part_id')) {
      context.handle(
        _sparePartIdMeta,
        sparePartId.isAcceptableOrUnknown(
          data['spare_part_id']!,
          _sparePartIdMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_sparePartIdMeta);
    }
    if (data.containsKey('vehicle_id')) {
      context.handle(
        _vehicleIdMeta,
        vehicleId.isAcceptableOrUnknown(data['vehicle_id']!, _vehicleIdMeta),
      );
    } else if (isInserting) {
      context.missing(_vehicleIdMeta);
    }
    if (data.containsKey('notes')) {
      context.handle(
        _notesMeta,
        notes.isAcceptableOrUnknown(data['notes']!, _notesMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {sparePartId, vehicleId};
  @override
  PartCompatibility map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return PartCompatibility(
      sparePartId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}spare_part_id'],
      )!,
      vehicleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}vehicle_id'],
      )!,
      notes: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}notes'],
      ),
    );
  }

  @override
  $PartCompatibilitiesTable createAlias(String alias) {
    return $PartCompatibilitiesTable(attachedDatabase, alias);
  }
}

class PartCompatibility extends DataClass
    implements Insertable<PartCompatibility> {
  final String sparePartId;
  final String vehicleId;
  final String? notes;
  const PartCompatibility({
    required this.sparePartId,
    required this.vehicleId,
    this.notes,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['spare_part_id'] = Variable<String>(sparePartId);
    map['vehicle_id'] = Variable<String>(vehicleId);
    if (!nullToAbsent || notes != null) {
      map['notes'] = Variable<String>(notes);
    }
    return map;
  }

  PartCompatibilitiesCompanion toCompanion(bool nullToAbsent) {
    return PartCompatibilitiesCompanion(
      sparePartId: Value(sparePartId),
      vehicleId: Value(vehicleId),
      notes: notes == null && nullToAbsent
          ? const Value.absent()
          : Value(notes),
    );
  }

  factory PartCompatibility.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return PartCompatibility(
      sparePartId: serializer.fromJson<String>(json['sparePartId']),
      vehicleId: serializer.fromJson<String>(json['vehicleId']),
      notes: serializer.fromJson<String?>(json['notes']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'sparePartId': serializer.toJson<String>(sparePartId),
      'vehicleId': serializer.toJson<String>(vehicleId),
      'notes': serializer.toJson<String?>(notes),
    };
  }

  PartCompatibility copyWith({
    String? sparePartId,
    String? vehicleId,
    Value<String?> notes = const Value.absent(),
  }) => PartCompatibility(
    sparePartId: sparePartId ?? this.sparePartId,
    vehicleId: vehicleId ?? this.vehicleId,
    notes: notes.present ? notes.value : this.notes,
  );
  PartCompatibility copyWithCompanion(PartCompatibilitiesCompanion data) {
    return PartCompatibility(
      sparePartId: data.sparePartId.present
          ? data.sparePartId.value
          : this.sparePartId,
      vehicleId: data.vehicleId.present ? data.vehicleId.value : this.vehicleId,
      notes: data.notes.present ? data.notes.value : this.notes,
    );
  }

  @override
  String toString() {
    return (StringBuffer('PartCompatibility(')
          ..write('sparePartId: $sparePartId, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('notes: $notes')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(sparePartId, vehicleId, notes);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is PartCompatibility &&
          other.sparePartId == this.sparePartId &&
          other.vehicleId == this.vehicleId &&
          other.notes == this.notes);
}

class PartCompatibilitiesCompanion extends UpdateCompanion<PartCompatibility> {
  final Value<String> sparePartId;
  final Value<String> vehicleId;
  final Value<String?> notes;
  final Value<int> rowid;
  const PartCompatibilitiesCompanion({
    this.sparePartId = const Value.absent(),
    this.vehicleId = const Value.absent(),
    this.notes = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  PartCompatibilitiesCompanion.insert({
    required String sparePartId,
    required String vehicleId,
    this.notes = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : sparePartId = Value(sparePartId),
       vehicleId = Value(vehicleId);
  static Insertable<PartCompatibility> custom({
    Expression<String>? sparePartId,
    Expression<String>? vehicleId,
    Expression<String>? notes,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (sparePartId != null) 'spare_part_id': sparePartId,
      if (vehicleId != null) 'vehicle_id': vehicleId,
      if (notes != null) 'notes': notes,
      if (rowid != null) 'rowid': rowid,
    });
  }

  PartCompatibilitiesCompanion copyWith({
    Value<String>? sparePartId,
    Value<String>? vehicleId,
    Value<String?>? notes,
    Value<int>? rowid,
  }) {
    return PartCompatibilitiesCompanion(
      sparePartId: sparePartId ?? this.sparePartId,
      vehicleId: vehicleId ?? this.vehicleId,
      notes: notes ?? this.notes,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (sparePartId.present) {
      map['spare_part_id'] = Variable<String>(sparePartId.value);
    }
    if (vehicleId.present) {
      map['vehicle_id'] = Variable<String>(vehicleId.value);
    }
    if (notes.present) {
      map['notes'] = Variable<String>(notes.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('PartCompatibilitiesCompanion(')
          ..write('sparePartId: $sparePartId, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('notes: $notes, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $ServiceItemsTable extends ServiceItems
    with TableInfo<$ServiceItemsTable, ServiceItem> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $ServiceItemsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _serviceRecordIdMeta = const VerificationMeta(
    'serviceRecordId',
  );
  @override
  late final GeneratedColumn<String> serviceRecordId = GeneratedColumn<String>(
    'service_record_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES service_records (id) ON DELETE CASCADE',
    ),
  );
  static const VerificationMeta _nameMeta = const VerificationMeta('name');
  @override
  late final GeneratedColumn<String> name = GeneratedColumn<String>(
    'name',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _categoryMeta = const VerificationMeta(
    'category',
  );
  @override
  late final GeneratedColumn<String> category = GeneratedColumn<String>(
    'category',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _quantityMilliMeta = const VerificationMeta(
    'quantityMilli',
  );
  @override
  late final GeneratedColumn<int> quantityMilli = GeneratedColumn<int>(
    'quantity_milli',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
    defaultValue: const Constant(1000),
  );
  static const VerificationMeta _unitPriceMeta = const VerificationMeta(
    'unitPrice',
  );
  @override
  late final GeneratedColumn<int> unitPrice = GeneratedColumn<int>(
    'unit_price',
    aliasedName,
    false,
    type: DriftSqlType.int,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _brandMeta = const VerificationMeta('brand');
  @override
  late final GeneratedColumn<String> brand = GeneratedColumn<String>(
    'brand',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _partNumberMeta = const VerificationMeta(
    'partNumber',
  );
  @override
  late final GeneratedColumn<String> partNumber = GeneratedColumn<String>(
    'part_number',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _supplierMeta = const VerificationMeta(
    'supplier',
  );
  @override
  late final GeneratedColumn<String> supplier = GeneratedColumn<String>(
    'supplier',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _sparePartIdMeta = const VerificationMeta(
    'sparePartId',
  );
  @override
  late final GeneratedColumn<String> sparePartId = GeneratedColumn<String>(
    'spare_part_id',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES spare_parts (id) ON DELETE SET NULL',
    ),
  );
  static const VerificationMeta _notesMeta = const VerificationMeta('notes');
  @override
  late final GeneratedColumn<String> notes = GeneratedColumn<String>(
    'notes',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    serviceRecordId,
    name,
    category,
    quantityMilli,
    unitPrice,
    brand,
    partNumber,
    supplier,
    sparePartId,
    notes,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'service_items';
  @override
  VerificationContext validateIntegrity(
    Insertable<ServiceItem> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('service_record_id')) {
      context.handle(
        _serviceRecordIdMeta,
        serviceRecordId.isAcceptableOrUnknown(
          data['service_record_id']!,
          _serviceRecordIdMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_serviceRecordIdMeta);
    }
    if (data.containsKey('name')) {
      context.handle(
        _nameMeta,
        name.isAcceptableOrUnknown(data['name']!, _nameMeta),
      );
    } else if (isInserting) {
      context.missing(_nameMeta);
    }
    if (data.containsKey('category')) {
      context.handle(
        _categoryMeta,
        category.isAcceptableOrUnknown(data['category']!, _categoryMeta),
      );
    } else if (isInserting) {
      context.missing(_categoryMeta);
    }
    if (data.containsKey('quantity_milli')) {
      context.handle(
        _quantityMilliMeta,
        quantityMilli.isAcceptableOrUnknown(
          data['quantity_milli']!,
          _quantityMilliMeta,
        ),
      );
    }
    if (data.containsKey('unit_price')) {
      context.handle(
        _unitPriceMeta,
        unitPrice.isAcceptableOrUnknown(data['unit_price']!, _unitPriceMeta),
      );
    } else if (isInserting) {
      context.missing(_unitPriceMeta);
    }
    if (data.containsKey('brand')) {
      context.handle(
        _brandMeta,
        brand.isAcceptableOrUnknown(data['brand']!, _brandMeta),
      );
    }
    if (data.containsKey('part_number')) {
      context.handle(
        _partNumberMeta,
        partNumber.isAcceptableOrUnknown(data['part_number']!, _partNumberMeta),
      );
    }
    if (data.containsKey('supplier')) {
      context.handle(
        _supplierMeta,
        supplier.isAcceptableOrUnknown(data['supplier']!, _supplierMeta),
      );
    }
    if (data.containsKey('spare_part_id')) {
      context.handle(
        _sparePartIdMeta,
        sparePartId.isAcceptableOrUnknown(
          data['spare_part_id']!,
          _sparePartIdMeta,
        ),
      );
    }
    if (data.containsKey('notes')) {
      context.handle(
        _notesMeta,
        notes.isAcceptableOrUnknown(data['notes']!, _notesMeta),
      );
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  ServiceItem map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return ServiceItem(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      serviceRecordId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}service_record_id'],
      )!,
      name: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}name'],
      )!,
      category: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}category'],
      )!,
      quantityMilli: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}quantity_milli'],
      )!,
      unitPrice: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}unit_price'],
      )!,
      brand: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}brand'],
      ),
      partNumber: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}part_number'],
      ),
      supplier: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}supplier'],
      ),
      sparePartId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}spare_part_id'],
      ),
      notes: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}notes'],
      ),
    );
  }

  @override
  $ServiceItemsTable createAlias(String alias) {
    return $ServiceItemsTable(attachedDatabase, alias);
  }
}

class ServiceItem extends DataClass implements Insertable<ServiceItem> {
  final String id;
  final String serviceRecordId;
  final String name;
  final String category;
  final int quantityMilli;
  final int unitPrice;
  final String? brand;
  final String? partNumber;
  final String? supplier;
  final String? sparePartId;
  final String? notes;
  const ServiceItem({
    required this.id,
    required this.serviceRecordId,
    required this.name,
    required this.category,
    required this.quantityMilli,
    required this.unitPrice,
    this.brand,
    this.partNumber,
    this.supplier,
    this.sparePartId,
    this.notes,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['service_record_id'] = Variable<String>(serviceRecordId);
    map['name'] = Variable<String>(name);
    map['category'] = Variable<String>(category);
    map['quantity_milli'] = Variable<int>(quantityMilli);
    map['unit_price'] = Variable<int>(unitPrice);
    if (!nullToAbsent || brand != null) {
      map['brand'] = Variable<String>(brand);
    }
    if (!nullToAbsent || partNumber != null) {
      map['part_number'] = Variable<String>(partNumber);
    }
    if (!nullToAbsent || supplier != null) {
      map['supplier'] = Variable<String>(supplier);
    }
    if (!nullToAbsent || sparePartId != null) {
      map['spare_part_id'] = Variable<String>(sparePartId);
    }
    if (!nullToAbsent || notes != null) {
      map['notes'] = Variable<String>(notes);
    }
    return map;
  }

  ServiceItemsCompanion toCompanion(bool nullToAbsent) {
    return ServiceItemsCompanion(
      id: Value(id),
      serviceRecordId: Value(serviceRecordId),
      name: Value(name),
      category: Value(category),
      quantityMilli: Value(quantityMilli),
      unitPrice: Value(unitPrice),
      brand: brand == null && nullToAbsent
          ? const Value.absent()
          : Value(brand),
      partNumber: partNumber == null && nullToAbsent
          ? const Value.absent()
          : Value(partNumber),
      supplier: supplier == null && nullToAbsent
          ? const Value.absent()
          : Value(supplier),
      sparePartId: sparePartId == null && nullToAbsent
          ? const Value.absent()
          : Value(sparePartId),
      notes: notes == null && nullToAbsent
          ? const Value.absent()
          : Value(notes),
    );
  }

  factory ServiceItem.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return ServiceItem(
      id: serializer.fromJson<String>(json['id']),
      serviceRecordId: serializer.fromJson<String>(json['serviceRecordId']),
      name: serializer.fromJson<String>(json['name']),
      category: serializer.fromJson<String>(json['category']),
      quantityMilli: serializer.fromJson<int>(json['quantityMilli']),
      unitPrice: serializer.fromJson<int>(json['unitPrice']),
      brand: serializer.fromJson<String?>(json['brand']),
      partNumber: serializer.fromJson<String?>(json['partNumber']),
      supplier: serializer.fromJson<String?>(json['supplier']),
      sparePartId: serializer.fromJson<String?>(json['sparePartId']),
      notes: serializer.fromJson<String?>(json['notes']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'serviceRecordId': serializer.toJson<String>(serviceRecordId),
      'name': serializer.toJson<String>(name),
      'category': serializer.toJson<String>(category),
      'quantityMilli': serializer.toJson<int>(quantityMilli),
      'unitPrice': serializer.toJson<int>(unitPrice),
      'brand': serializer.toJson<String?>(brand),
      'partNumber': serializer.toJson<String?>(partNumber),
      'supplier': serializer.toJson<String?>(supplier),
      'sparePartId': serializer.toJson<String?>(sparePartId),
      'notes': serializer.toJson<String?>(notes),
    };
  }

  ServiceItem copyWith({
    String? id,
    String? serviceRecordId,
    String? name,
    String? category,
    int? quantityMilli,
    int? unitPrice,
    Value<String?> brand = const Value.absent(),
    Value<String?> partNumber = const Value.absent(),
    Value<String?> supplier = const Value.absent(),
    Value<String?> sparePartId = const Value.absent(),
    Value<String?> notes = const Value.absent(),
  }) => ServiceItem(
    id: id ?? this.id,
    serviceRecordId: serviceRecordId ?? this.serviceRecordId,
    name: name ?? this.name,
    category: category ?? this.category,
    quantityMilli: quantityMilli ?? this.quantityMilli,
    unitPrice: unitPrice ?? this.unitPrice,
    brand: brand.present ? brand.value : this.brand,
    partNumber: partNumber.present ? partNumber.value : this.partNumber,
    supplier: supplier.present ? supplier.value : this.supplier,
    sparePartId: sparePartId.present ? sparePartId.value : this.sparePartId,
    notes: notes.present ? notes.value : this.notes,
  );
  ServiceItem copyWithCompanion(ServiceItemsCompanion data) {
    return ServiceItem(
      id: data.id.present ? data.id.value : this.id,
      serviceRecordId: data.serviceRecordId.present
          ? data.serviceRecordId.value
          : this.serviceRecordId,
      name: data.name.present ? data.name.value : this.name,
      category: data.category.present ? data.category.value : this.category,
      quantityMilli: data.quantityMilli.present
          ? data.quantityMilli.value
          : this.quantityMilli,
      unitPrice: data.unitPrice.present ? data.unitPrice.value : this.unitPrice,
      brand: data.brand.present ? data.brand.value : this.brand,
      partNumber: data.partNumber.present
          ? data.partNumber.value
          : this.partNumber,
      supplier: data.supplier.present ? data.supplier.value : this.supplier,
      sparePartId: data.sparePartId.present
          ? data.sparePartId.value
          : this.sparePartId,
      notes: data.notes.present ? data.notes.value : this.notes,
    );
  }

  @override
  String toString() {
    return (StringBuffer('ServiceItem(')
          ..write('id: $id, ')
          ..write('serviceRecordId: $serviceRecordId, ')
          ..write('name: $name, ')
          ..write('category: $category, ')
          ..write('quantityMilli: $quantityMilli, ')
          ..write('unitPrice: $unitPrice, ')
          ..write('brand: $brand, ')
          ..write('partNumber: $partNumber, ')
          ..write('supplier: $supplier, ')
          ..write('sparePartId: $sparePartId, ')
          ..write('notes: $notes')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    serviceRecordId,
    name,
    category,
    quantityMilli,
    unitPrice,
    brand,
    partNumber,
    supplier,
    sparePartId,
    notes,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is ServiceItem &&
          other.id == this.id &&
          other.serviceRecordId == this.serviceRecordId &&
          other.name == this.name &&
          other.category == this.category &&
          other.quantityMilli == this.quantityMilli &&
          other.unitPrice == this.unitPrice &&
          other.brand == this.brand &&
          other.partNumber == this.partNumber &&
          other.supplier == this.supplier &&
          other.sparePartId == this.sparePartId &&
          other.notes == this.notes);
}

class ServiceItemsCompanion extends UpdateCompanion<ServiceItem> {
  final Value<String> id;
  final Value<String> serviceRecordId;
  final Value<String> name;
  final Value<String> category;
  final Value<int> quantityMilli;
  final Value<int> unitPrice;
  final Value<String?> brand;
  final Value<String?> partNumber;
  final Value<String?> supplier;
  final Value<String?> sparePartId;
  final Value<String?> notes;
  final Value<int> rowid;
  const ServiceItemsCompanion({
    this.id = const Value.absent(),
    this.serviceRecordId = const Value.absent(),
    this.name = const Value.absent(),
    this.category = const Value.absent(),
    this.quantityMilli = const Value.absent(),
    this.unitPrice = const Value.absent(),
    this.brand = const Value.absent(),
    this.partNumber = const Value.absent(),
    this.supplier = const Value.absent(),
    this.sparePartId = const Value.absent(),
    this.notes = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  ServiceItemsCompanion.insert({
    required String id,
    required String serviceRecordId,
    required String name,
    required String category,
    this.quantityMilli = const Value.absent(),
    required int unitPrice,
    this.brand = const Value.absent(),
    this.partNumber = const Value.absent(),
    this.supplier = const Value.absent(),
    this.sparePartId = const Value.absent(),
    this.notes = const Value.absent(),
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       serviceRecordId = Value(serviceRecordId),
       name = Value(name),
       category = Value(category),
       unitPrice = Value(unitPrice);
  static Insertable<ServiceItem> custom({
    Expression<String>? id,
    Expression<String>? serviceRecordId,
    Expression<String>? name,
    Expression<String>? category,
    Expression<int>? quantityMilli,
    Expression<int>? unitPrice,
    Expression<String>? brand,
    Expression<String>? partNumber,
    Expression<String>? supplier,
    Expression<String>? sparePartId,
    Expression<String>? notes,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (serviceRecordId != null) 'service_record_id': serviceRecordId,
      if (name != null) 'name': name,
      if (category != null) 'category': category,
      if (quantityMilli != null) 'quantity_milli': quantityMilli,
      if (unitPrice != null) 'unit_price': unitPrice,
      if (brand != null) 'brand': brand,
      if (partNumber != null) 'part_number': partNumber,
      if (supplier != null) 'supplier': supplier,
      if (sparePartId != null) 'spare_part_id': sparePartId,
      if (notes != null) 'notes': notes,
      if (rowid != null) 'rowid': rowid,
    });
  }

  ServiceItemsCompanion copyWith({
    Value<String>? id,
    Value<String>? serviceRecordId,
    Value<String>? name,
    Value<String>? category,
    Value<int>? quantityMilli,
    Value<int>? unitPrice,
    Value<String?>? brand,
    Value<String?>? partNumber,
    Value<String?>? supplier,
    Value<String?>? sparePartId,
    Value<String?>? notes,
    Value<int>? rowid,
  }) {
    return ServiceItemsCompanion(
      id: id ?? this.id,
      serviceRecordId: serviceRecordId ?? this.serviceRecordId,
      name: name ?? this.name,
      category: category ?? this.category,
      quantityMilli: quantityMilli ?? this.quantityMilli,
      unitPrice: unitPrice ?? this.unitPrice,
      brand: brand ?? this.brand,
      partNumber: partNumber ?? this.partNumber,
      supplier: supplier ?? this.supplier,
      sparePartId: sparePartId ?? this.sparePartId,
      notes: notes ?? this.notes,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (serviceRecordId.present) {
      map['service_record_id'] = Variable<String>(serviceRecordId.value);
    }
    if (name.present) {
      map['name'] = Variable<String>(name.value);
    }
    if (category.present) {
      map['category'] = Variable<String>(category.value);
    }
    if (quantityMilli.present) {
      map['quantity_milli'] = Variable<int>(quantityMilli.value);
    }
    if (unitPrice.present) {
      map['unit_price'] = Variable<int>(unitPrice.value);
    }
    if (brand.present) {
      map['brand'] = Variable<String>(brand.value);
    }
    if (partNumber.present) {
      map['part_number'] = Variable<String>(partNumber.value);
    }
    if (supplier.present) {
      map['supplier'] = Variable<String>(supplier.value);
    }
    if (sparePartId.present) {
      map['spare_part_id'] = Variable<String>(sparePartId.value);
    }
    if (notes.present) {
      map['notes'] = Variable<String>(notes.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('ServiceItemsCompanion(')
          ..write('id: $id, ')
          ..write('serviceRecordId: $serviceRecordId, ')
          ..write('name: $name, ')
          ..write('category: $category, ')
          ..write('quantityMilli: $quantityMilli, ')
          ..write('unitPrice: $unitPrice, ')
          ..write('brand: $brand, ')
          ..write('partNumber: $partNumber, ')
          ..write('supplier: $supplier, ')
          ..write('sparePartId: $sparePartId, ')
          ..write('notes: $notes, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $ServiceAttachmentsTable extends ServiceAttachments
    with TableInfo<$ServiceAttachmentsTable, ServiceAttachment> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $ServiceAttachmentsTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _serviceRecordIdMeta = const VerificationMeta(
    'serviceRecordId',
  );
  @override
  late final GeneratedColumn<String> serviceRecordId = GeneratedColumn<String>(
    'service_record_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES service_records (id) ON DELETE CASCADE',
    ),
  );
  static const VerificationMeta _relativePathMeta = const VerificationMeta(
    'relativePath',
  );
  @override
  late final GeneratedColumn<String> relativePath = GeneratedColumn<String>(
    'relative_path',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    serviceRecordId,
    relativePath,
    createdAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'service_attachments';
  @override
  VerificationContext validateIntegrity(
    Insertable<ServiceAttachment> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('service_record_id')) {
      context.handle(
        _serviceRecordIdMeta,
        serviceRecordId.isAcceptableOrUnknown(
          data['service_record_id']!,
          _serviceRecordIdMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_serviceRecordIdMeta);
    }
    if (data.containsKey('relative_path')) {
      context.handle(
        _relativePathMeta,
        relativePath.isAcceptableOrUnknown(
          data['relative_path']!,
          _relativePathMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_relativePathMeta);
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  ServiceAttachment map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return ServiceAttachment(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      serviceRecordId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}service_record_id'],
      )!,
      relativePath: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}relative_path'],
      )!,
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
    );
  }

  @override
  $ServiceAttachmentsTable createAlias(String alias) {
    return $ServiceAttachmentsTable(attachedDatabase, alias);
  }
}

class ServiceAttachment extends DataClass
    implements Insertable<ServiceAttachment> {
  final String id;
  final String serviceRecordId;
  final String relativePath;
  final DateTime createdAt;
  const ServiceAttachment({
    required this.id,
    required this.serviceRecordId,
    required this.relativePath,
    required this.createdAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['service_record_id'] = Variable<String>(serviceRecordId);
    map['relative_path'] = Variable<String>(relativePath);
    map['created_at'] = Variable<DateTime>(createdAt);
    return map;
  }

  ServiceAttachmentsCompanion toCompanion(bool nullToAbsent) {
    return ServiceAttachmentsCompanion(
      id: Value(id),
      serviceRecordId: Value(serviceRecordId),
      relativePath: Value(relativePath),
      createdAt: Value(createdAt),
    );
  }

  factory ServiceAttachment.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return ServiceAttachment(
      id: serializer.fromJson<String>(json['id']),
      serviceRecordId: serializer.fromJson<String>(json['serviceRecordId']),
      relativePath: serializer.fromJson<String>(json['relativePath']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'serviceRecordId': serializer.toJson<String>(serviceRecordId),
      'relativePath': serializer.toJson<String>(relativePath),
      'createdAt': serializer.toJson<DateTime>(createdAt),
    };
  }

  ServiceAttachment copyWith({
    String? id,
    String? serviceRecordId,
    String? relativePath,
    DateTime? createdAt,
  }) => ServiceAttachment(
    id: id ?? this.id,
    serviceRecordId: serviceRecordId ?? this.serviceRecordId,
    relativePath: relativePath ?? this.relativePath,
    createdAt: createdAt ?? this.createdAt,
  );
  ServiceAttachment copyWithCompanion(ServiceAttachmentsCompanion data) {
    return ServiceAttachment(
      id: data.id.present ? data.id.value : this.id,
      serviceRecordId: data.serviceRecordId.present
          ? data.serviceRecordId.value
          : this.serviceRecordId,
      relativePath: data.relativePath.present
          ? data.relativePath.value
          : this.relativePath,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('ServiceAttachment(')
          ..write('id: $id, ')
          ..write('serviceRecordId: $serviceRecordId, ')
          ..write('relativePath: $relativePath, ')
          ..write('createdAt: $createdAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(id, serviceRecordId, relativePath, createdAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is ServiceAttachment &&
          other.id == this.id &&
          other.serviceRecordId == this.serviceRecordId &&
          other.relativePath == this.relativePath &&
          other.createdAt == this.createdAt);
}

class ServiceAttachmentsCompanion extends UpdateCompanion<ServiceAttachment> {
  final Value<String> id;
  final Value<String> serviceRecordId;
  final Value<String> relativePath;
  final Value<DateTime> createdAt;
  final Value<int> rowid;
  const ServiceAttachmentsCompanion({
    this.id = const Value.absent(),
    this.serviceRecordId = const Value.absent(),
    this.relativePath = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  ServiceAttachmentsCompanion.insert({
    required String id,
    required String serviceRecordId,
    required String relativePath,
    required DateTime createdAt,
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       serviceRecordId = Value(serviceRecordId),
       relativePath = Value(relativePath),
       createdAt = Value(createdAt);
  static Insertable<ServiceAttachment> custom({
    Expression<String>? id,
    Expression<String>? serviceRecordId,
    Expression<String>? relativePath,
    Expression<DateTime>? createdAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (serviceRecordId != null) 'service_record_id': serviceRecordId,
      if (relativePath != null) 'relative_path': relativePath,
      if (createdAt != null) 'created_at': createdAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  ServiceAttachmentsCompanion copyWith({
    Value<String>? id,
    Value<String>? serviceRecordId,
    Value<String>? relativePath,
    Value<DateTime>? createdAt,
    Value<int>? rowid,
  }) {
    return ServiceAttachmentsCompanion(
      id: id ?? this.id,
      serviceRecordId: serviceRecordId ?? this.serviceRecordId,
      relativePath: relativePath ?? this.relativePath,
      createdAt: createdAt ?? this.createdAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (serviceRecordId.present) {
      map['service_record_id'] = Variable<String>(serviceRecordId.value);
    }
    if (relativePath.present) {
      map['relative_path'] = Variable<String>(relativePath.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('ServiceAttachmentsCompanion(')
          ..write('id: $id, ')
          ..write('serviceRecordId: $serviceRecordId, ')
          ..write('relativePath: $relativePath, ')
          ..write('createdAt: $createdAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

class $RepairIssuesTable extends RepairIssues
    with TableInfo<$RepairIssuesTable, RepairIssue> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $RepairIssuesTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<String> id = GeneratedColumn<String>(
    'id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _vehicleIdMeta = const VerificationMeta(
    'vehicleId',
  );
  @override
  late final GeneratedColumn<String> vehicleId = GeneratedColumn<String>(
    'vehicle_id',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES vehicles (id)',
    ),
  );
  static const VerificationMeta _titleMeta = const VerificationMeta('title');
  @override
  late final GeneratedColumn<String> title = GeneratedColumn<String>(
    'title',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _descriptionMeta = const VerificationMeta(
    'description',
  );
  @override
  late final GeneratedColumn<String> description = GeneratedColumn<String>(
    'description',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _identifiedDateMeta = const VerificationMeta(
    'identifiedDate',
  );
  @override
  late final GeneratedColumn<String> identifiedDate = GeneratedColumn<String>(
    'identified_date',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _priorityMeta = const VerificationMeta(
    'priority',
  );
  @override
  late final GeneratedColumn<String> priority = GeneratedColumn<String>(
    'priority',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _statusMeta = const VerificationMeta('status');
  @override
  late final GeneratedColumn<String> status = GeneratedColumn<String>(
    'status',
    aliasedName,
    false,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultValue: const Constant('open'),
  );
  static const VerificationMeta _estimatedCostMeta = const VerificationMeta(
    'estimatedCost',
  );
  @override
  late final GeneratedColumn<int> estimatedCost = GeneratedColumn<int>(
    'estimated_cost',
    aliasedName,
    true,
    type: DriftSqlType.int,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _targetDateMeta = const VerificationMeta(
    'targetDate',
  );
  @override
  late final GeneratedColumn<String> targetDate = GeneratedColumn<String>(
    'target_date',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _resolvedDateMeta = const VerificationMeta(
    'resolvedDate',
  );
  @override
  late final GeneratedColumn<String> resolvedDate = GeneratedColumn<String>(
    'resolved_date',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
  );
  static const VerificationMeta _serviceRecordIdMeta = const VerificationMeta(
    'serviceRecordId',
  );
  @override
  late final GeneratedColumn<String> serviceRecordId = GeneratedColumn<String>(
    'service_record_id',
    aliasedName,
    true,
    type: DriftSqlType.string,
    requiredDuringInsert: false,
    defaultConstraints: GeneratedColumn.constraintIsAlways(
      'REFERENCES service_records (id) ON DELETE SET NULL',
    ),
  );
  static const VerificationMeta _createdAtMeta = const VerificationMeta(
    'createdAt',
  );
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
    'created_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  static const VerificationMeta _updatedAtMeta = const VerificationMeta(
    'updatedAt',
  );
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
    'updated_at',
    aliasedName,
    false,
    type: DriftSqlType.dateTime,
    requiredDuringInsert: true,
  );
  @override
  List<GeneratedColumn> get $columns => [
    id,
    vehicleId,
    title,
    description,
    identifiedDate,
    priority,
    status,
    estimatedCost,
    targetDate,
    resolvedDate,
    serviceRecordId,
    createdAt,
    updatedAt,
  ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'repair_issues';
  @override
  VerificationContext validateIntegrity(
    Insertable<RepairIssue> instance, {
    bool isInserting = false,
  }) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    } else if (isInserting) {
      context.missing(_idMeta);
    }
    if (data.containsKey('vehicle_id')) {
      context.handle(
        _vehicleIdMeta,
        vehicleId.isAcceptableOrUnknown(data['vehicle_id']!, _vehicleIdMeta),
      );
    } else if (isInserting) {
      context.missing(_vehicleIdMeta);
    }
    if (data.containsKey('title')) {
      context.handle(
        _titleMeta,
        title.isAcceptableOrUnknown(data['title']!, _titleMeta),
      );
    } else if (isInserting) {
      context.missing(_titleMeta);
    }
    if (data.containsKey('description')) {
      context.handle(
        _descriptionMeta,
        description.isAcceptableOrUnknown(
          data['description']!,
          _descriptionMeta,
        ),
      );
    }
    if (data.containsKey('identified_date')) {
      context.handle(
        _identifiedDateMeta,
        identifiedDate.isAcceptableOrUnknown(
          data['identified_date']!,
          _identifiedDateMeta,
        ),
      );
    } else if (isInserting) {
      context.missing(_identifiedDateMeta);
    }
    if (data.containsKey('priority')) {
      context.handle(
        _priorityMeta,
        priority.isAcceptableOrUnknown(data['priority']!, _priorityMeta),
      );
    } else if (isInserting) {
      context.missing(_priorityMeta);
    }
    if (data.containsKey('status')) {
      context.handle(
        _statusMeta,
        status.isAcceptableOrUnknown(data['status']!, _statusMeta),
      );
    }
    if (data.containsKey('estimated_cost')) {
      context.handle(
        _estimatedCostMeta,
        estimatedCost.isAcceptableOrUnknown(
          data['estimated_cost']!,
          _estimatedCostMeta,
        ),
      );
    }
    if (data.containsKey('target_date')) {
      context.handle(
        _targetDateMeta,
        targetDate.isAcceptableOrUnknown(data['target_date']!, _targetDateMeta),
      );
    }
    if (data.containsKey('resolved_date')) {
      context.handle(
        _resolvedDateMeta,
        resolvedDate.isAcceptableOrUnknown(
          data['resolved_date']!,
          _resolvedDateMeta,
        ),
      );
    }
    if (data.containsKey('service_record_id')) {
      context.handle(
        _serviceRecordIdMeta,
        serviceRecordId.isAcceptableOrUnknown(
          data['service_record_id']!,
          _serviceRecordIdMeta,
        ),
      );
    }
    if (data.containsKey('created_at')) {
      context.handle(
        _createdAtMeta,
        createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta),
      );
    } else if (isInserting) {
      context.missing(_createdAtMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(
        _updatedAtMeta,
        updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta),
      );
    } else if (isInserting) {
      context.missing(_updatedAtMeta);
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  RepairIssue map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return RepairIssue(
      id: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}id'],
      )!,
      vehicleId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}vehicle_id'],
      )!,
      title: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}title'],
      )!,
      description: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}description'],
      ),
      identifiedDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}identified_date'],
      )!,
      priority: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}priority'],
      )!,
      status: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}status'],
      )!,
      estimatedCost: attachedDatabase.typeMapping.read(
        DriftSqlType.int,
        data['${effectivePrefix}estimated_cost'],
      ),
      targetDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}target_date'],
      ),
      resolvedDate: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}resolved_date'],
      ),
      serviceRecordId: attachedDatabase.typeMapping.read(
        DriftSqlType.string,
        data['${effectivePrefix}service_record_id'],
      ),
      createdAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}created_at'],
      )!,
      updatedAt: attachedDatabase.typeMapping.read(
        DriftSqlType.dateTime,
        data['${effectivePrefix}updated_at'],
      )!,
    );
  }

  @override
  $RepairIssuesTable createAlias(String alias) {
    return $RepairIssuesTable(attachedDatabase, alias);
  }
}

class RepairIssue extends DataClass implements Insertable<RepairIssue> {
  final String id;
  final String vehicleId;
  final String title;
  final String? description;
  final String identifiedDate;
  final String priority;
  final String status;
  final int? estimatedCost;
  final String? targetDate;
  final String? resolvedDate;
  final String? serviceRecordId;
  final DateTime createdAt;
  final DateTime updatedAt;
  const RepairIssue({
    required this.id,
    required this.vehicleId,
    required this.title,
    this.description,
    required this.identifiedDate,
    required this.priority,
    required this.status,
    this.estimatedCost,
    this.targetDate,
    this.resolvedDate,
    this.serviceRecordId,
    required this.createdAt,
    required this.updatedAt,
  });
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<String>(id);
    map['vehicle_id'] = Variable<String>(vehicleId);
    map['title'] = Variable<String>(title);
    if (!nullToAbsent || description != null) {
      map['description'] = Variable<String>(description);
    }
    map['identified_date'] = Variable<String>(identifiedDate);
    map['priority'] = Variable<String>(priority);
    map['status'] = Variable<String>(status);
    if (!nullToAbsent || estimatedCost != null) {
      map['estimated_cost'] = Variable<int>(estimatedCost);
    }
    if (!nullToAbsent || targetDate != null) {
      map['target_date'] = Variable<String>(targetDate);
    }
    if (!nullToAbsent || resolvedDate != null) {
      map['resolved_date'] = Variable<String>(resolvedDate);
    }
    if (!nullToAbsent || serviceRecordId != null) {
      map['service_record_id'] = Variable<String>(serviceRecordId);
    }
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    return map;
  }

  RepairIssuesCompanion toCompanion(bool nullToAbsent) {
    return RepairIssuesCompanion(
      id: Value(id),
      vehicleId: Value(vehicleId),
      title: Value(title),
      description: description == null && nullToAbsent
          ? const Value.absent()
          : Value(description),
      identifiedDate: Value(identifiedDate),
      priority: Value(priority),
      status: Value(status),
      estimatedCost: estimatedCost == null && nullToAbsent
          ? const Value.absent()
          : Value(estimatedCost),
      targetDate: targetDate == null && nullToAbsent
          ? const Value.absent()
          : Value(targetDate),
      resolvedDate: resolvedDate == null && nullToAbsent
          ? const Value.absent()
          : Value(resolvedDate),
      serviceRecordId: serviceRecordId == null && nullToAbsent
          ? const Value.absent()
          : Value(serviceRecordId),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
    );
  }

  factory RepairIssue.fromJson(
    Map<String, dynamic> json, {
    ValueSerializer? serializer,
  }) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return RepairIssue(
      id: serializer.fromJson<String>(json['id']),
      vehicleId: serializer.fromJson<String>(json['vehicleId']),
      title: serializer.fromJson<String>(json['title']),
      description: serializer.fromJson<String?>(json['description']),
      identifiedDate: serializer.fromJson<String>(json['identifiedDate']),
      priority: serializer.fromJson<String>(json['priority']),
      status: serializer.fromJson<String>(json['status']),
      estimatedCost: serializer.fromJson<int?>(json['estimatedCost']),
      targetDate: serializer.fromJson<String?>(json['targetDate']),
      resolvedDate: serializer.fromJson<String?>(json['resolvedDate']),
      serviceRecordId: serializer.fromJson<String?>(json['serviceRecordId']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<String>(id),
      'vehicleId': serializer.toJson<String>(vehicleId),
      'title': serializer.toJson<String>(title),
      'description': serializer.toJson<String?>(description),
      'identifiedDate': serializer.toJson<String>(identifiedDate),
      'priority': serializer.toJson<String>(priority),
      'status': serializer.toJson<String>(status),
      'estimatedCost': serializer.toJson<int?>(estimatedCost),
      'targetDate': serializer.toJson<String?>(targetDate),
      'resolvedDate': serializer.toJson<String?>(resolvedDate),
      'serviceRecordId': serializer.toJson<String?>(serviceRecordId),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
    };
  }

  RepairIssue copyWith({
    String? id,
    String? vehicleId,
    String? title,
    Value<String?> description = const Value.absent(),
    String? identifiedDate,
    String? priority,
    String? status,
    Value<int?> estimatedCost = const Value.absent(),
    Value<String?> targetDate = const Value.absent(),
    Value<String?> resolvedDate = const Value.absent(),
    Value<String?> serviceRecordId = const Value.absent(),
    DateTime? createdAt,
    DateTime? updatedAt,
  }) => RepairIssue(
    id: id ?? this.id,
    vehicleId: vehicleId ?? this.vehicleId,
    title: title ?? this.title,
    description: description.present ? description.value : this.description,
    identifiedDate: identifiedDate ?? this.identifiedDate,
    priority: priority ?? this.priority,
    status: status ?? this.status,
    estimatedCost: estimatedCost.present
        ? estimatedCost.value
        : this.estimatedCost,
    targetDate: targetDate.present ? targetDate.value : this.targetDate,
    resolvedDate: resolvedDate.present ? resolvedDate.value : this.resolvedDate,
    serviceRecordId: serviceRecordId.present
        ? serviceRecordId.value
        : this.serviceRecordId,
    createdAt: createdAt ?? this.createdAt,
    updatedAt: updatedAt ?? this.updatedAt,
  );
  RepairIssue copyWithCompanion(RepairIssuesCompanion data) {
    return RepairIssue(
      id: data.id.present ? data.id.value : this.id,
      vehicleId: data.vehicleId.present ? data.vehicleId.value : this.vehicleId,
      title: data.title.present ? data.title.value : this.title,
      description: data.description.present
          ? data.description.value
          : this.description,
      identifiedDate: data.identifiedDate.present
          ? data.identifiedDate.value
          : this.identifiedDate,
      priority: data.priority.present ? data.priority.value : this.priority,
      status: data.status.present ? data.status.value : this.status,
      estimatedCost: data.estimatedCost.present
          ? data.estimatedCost.value
          : this.estimatedCost,
      targetDate: data.targetDate.present
          ? data.targetDate.value
          : this.targetDate,
      resolvedDate: data.resolvedDate.present
          ? data.resolvedDate.value
          : this.resolvedDate,
      serviceRecordId: data.serviceRecordId.present
          ? data.serviceRecordId.value
          : this.serviceRecordId,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('RepairIssue(')
          ..write('id: $id, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('title: $title, ')
          ..write('description: $description, ')
          ..write('identifiedDate: $identifiedDate, ')
          ..write('priority: $priority, ')
          ..write('status: $status, ')
          ..write('estimatedCost: $estimatedCost, ')
          ..write('targetDate: $targetDate, ')
          ..write('resolvedDate: $resolvedDate, ')
          ..write('serviceRecordId: $serviceRecordId, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
    id,
    vehicleId,
    title,
    description,
    identifiedDate,
    priority,
    status,
    estimatedCost,
    targetDate,
    resolvedDate,
    serviceRecordId,
    createdAt,
    updatedAt,
  );
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is RepairIssue &&
          other.id == this.id &&
          other.vehicleId == this.vehicleId &&
          other.title == this.title &&
          other.description == this.description &&
          other.identifiedDate == this.identifiedDate &&
          other.priority == this.priority &&
          other.status == this.status &&
          other.estimatedCost == this.estimatedCost &&
          other.targetDate == this.targetDate &&
          other.resolvedDate == this.resolvedDate &&
          other.serviceRecordId == this.serviceRecordId &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt);
}

class RepairIssuesCompanion extends UpdateCompanion<RepairIssue> {
  final Value<String> id;
  final Value<String> vehicleId;
  final Value<String> title;
  final Value<String?> description;
  final Value<String> identifiedDate;
  final Value<String> priority;
  final Value<String> status;
  final Value<int?> estimatedCost;
  final Value<String?> targetDate;
  final Value<String?> resolvedDate;
  final Value<String?> serviceRecordId;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  final Value<int> rowid;
  const RepairIssuesCompanion({
    this.id = const Value.absent(),
    this.vehicleId = const Value.absent(),
    this.title = const Value.absent(),
    this.description = const Value.absent(),
    this.identifiedDate = const Value.absent(),
    this.priority = const Value.absent(),
    this.status = const Value.absent(),
    this.estimatedCost = const Value.absent(),
    this.targetDate = const Value.absent(),
    this.resolvedDate = const Value.absent(),
    this.serviceRecordId = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  RepairIssuesCompanion.insert({
    required String id,
    required String vehicleId,
    required String title,
    this.description = const Value.absent(),
    required String identifiedDate,
    required String priority,
    this.status = const Value.absent(),
    this.estimatedCost = const Value.absent(),
    this.targetDate = const Value.absent(),
    this.resolvedDate = const Value.absent(),
    this.serviceRecordId = const Value.absent(),
    required DateTime createdAt,
    required DateTime updatedAt,
    this.rowid = const Value.absent(),
  }) : id = Value(id),
       vehicleId = Value(vehicleId),
       title = Value(title),
       identifiedDate = Value(identifiedDate),
       priority = Value(priority),
       createdAt = Value(createdAt),
       updatedAt = Value(updatedAt);
  static Insertable<RepairIssue> custom({
    Expression<String>? id,
    Expression<String>? vehicleId,
    Expression<String>? title,
    Expression<String>? description,
    Expression<String>? identifiedDate,
    Expression<String>? priority,
    Expression<String>? status,
    Expression<int>? estimatedCost,
    Expression<String>? targetDate,
    Expression<String>? resolvedDate,
    Expression<String>? serviceRecordId,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (vehicleId != null) 'vehicle_id': vehicleId,
      if (title != null) 'title': title,
      if (description != null) 'description': description,
      if (identifiedDate != null) 'identified_date': identifiedDate,
      if (priority != null) 'priority': priority,
      if (status != null) 'status': status,
      if (estimatedCost != null) 'estimated_cost': estimatedCost,
      if (targetDate != null) 'target_date': targetDate,
      if (resolvedDate != null) 'resolved_date': resolvedDate,
      if (serviceRecordId != null) 'service_record_id': serviceRecordId,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  RepairIssuesCompanion copyWith({
    Value<String>? id,
    Value<String>? vehicleId,
    Value<String>? title,
    Value<String?>? description,
    Value<String>? identifiedDate,
    Value<String>? priority,
    Value<String>? status,
    Value<int?>? estimatedCost,
    Value<String?>? targetDate,
    Value<String?>? resolvedDate,
    Value<String?>? serviceRecordId,
    Value<DateTime>? createdAt,
    Value<DateTime>? updatedAt,
    Value<int>? rowid,
  }) {
    return RepairIssuesCompanion(
      id: id ?? this.id,
      vehicleId: vehicleId ?? this.vehicleId,
      title: title ?? this.title,
      description: description ?? this.description,
      identifiedDate: identifiedDate ?? this.identifiedDate,
      priority: priority ?? this.priority,
      status: status ?? this.status,
      estimatedCost: estimatedCost ?? this.estimatedCost,
      targetDate: targetDate ?? this.targetDate,
      resolvedDate: resolvedDate ?? this.resolvedDate,
      serviceRecordId: serviceRecordId ?? this.serviceRecordId,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<String>(id.value);
    }
    if (vehicleId.present) {
      map['vehicle_id'] = Variable<String>(vehicleId.value);
    }
    if (title.present) {
      map['title'] = Variable<String>(title.value);
    }
    if (description.present) {
      map['description'] = Variable<String>(description.value);
    }
    if (identifiedDate.present) {
      map['identified_date'] = Variable<String>(identifiedDate.value);
    }
    if (priority.present) {
      map['priority'] = Variable<String>(priority.value);
    }
    if (status.present) {
      map['status'] = Variable<String>(status.value);
    }
    if (estimatedCost.present) {
      map['estimated_cost'] = Variable<int>(estimatedCost.value);
    }
    if (targetDate.present) {
      map['target_date'] = Variable<String>(targetDate.value);
    }
    if (resolvedDate.present) {
      map['resolved_date'] = Variable<String>(resolvedDate.value);
    }
    if (serviceRecordId.present) {
      map['service_record_id'] = Variable<String>(serviceRecordId.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('RepairIssuesCompanion(')
          ..write('id: $id, ')
          ..write('vehicleId: $vehicleId, ')
          ..write('title: $title, ')
          ..write('description: $description, ')
          ..write('identifiedDate: $identifiedDate, ')
          ..write('priority: $priority, ')
          ..write('status: $status, ')
          ..write('estimatedCost: $estimatedCost, ')
          ..write('targetDate: $targetDate, ')
          ..write('resolvedDate: $resolvedDate, ')
          ..write('serviceRecordId: $serviceRecordId, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

abstract class _$AppDatabase extends GeneratedDatabase {
  _$AppDatabase(QueryExecutor e) : super(e);
  $AppDatabaseManager get managers => $AppDatabaseManager(this);
  late final $VehiclesTable vehicles = $VehiclesTable(this);
  late final $OdometerReadingsTable odometerReadings = $OdometerReadingsTable(
    this,
  );
  late final $AppSettingsTable appSettings = $AppSettingsTable(this);
  late final $MaintenanceTemplatesTable maintenanceTemplates =
      $MaintenanceTemplatesTable(this);
  late final $MaintenanceSchedulesTable maintenanceSchedules =
      $MaintenanceSchedulesTable(this);
  late final $ServiceRecordsTable serviceRecords = $ServiceRecordsTable(this);
  late final $MaintenanceEventsTable maintenanceEvents =
      $MaintenanceEventsTable(this);
  late final $MaintenanceAdjustmentsTable maintenanceAdjustments =
      $MaintenanceAdjustmentsTable(this);
  late final $MaintenanceSnoozesTable maintenanceSnoozes =
      $MaintenanceSnoozesTable(this);
  late final $SparePartsTable spareParts = $SparePartsTable(this);
  late final $PartCompatibilitiesTable partCompatibilities =
      $PartCompatibilitiesTable(this);
  late final $ServiceItemsTable serviceItems = $ServiceItemsTable(this);
  late final $ServiceAttachmentsTable serviceAttachments =
      $ServiceAttachmentsTable(this);
  late final $RepairIssuesTable repairIssues = $RepairIssuesTable(this);
  late final Index odometerVehicleDate = Index(
    'odometer_vehicle_date',
    'CREATE INDEX odometer_vehicle_date ON odometer_readings (vehicle_id, reading_date)',
  );
  late final Index maintenanceVehicle = Index(
    'maintenance_vehicle',
    'CREATE INDEX maintenance_vehicle ON maintenance_schedules (vehicle_id)',
  );
  late final Index maintenanceVehicleTemplate = Index(
    'maintenance_vehicle_template',
    'CREATE UNIQUE INDEX maintenance_vehicle_template ON maintenance_schedules (vehicle_id, template_id)',
  );
  late final Index serviceVehicleDate = Index(
    'service_vehicle_date',
    'CREATE INDEX service_vehicle_date ON service_records (vehicle_id, service_date)',
  );
  late final Index maintenanceEventScheduleDate = Index(
    'maintenance_event_schedule_date',
    'CREATE INDEX maintenance_event_schedule_date ON maintenance_events (schedule_id, completed_date)',
  );
  late final Index maintenanceEventService = Index(
    'maintenance_event_service',
    'CREATE INDEX maintenance_event_service ON maintenance_events (service_record_id)',
  );
  late final Index partCompatibilityVehicle = Index(
    'part_compatibility_vehicle',
    'CREATE INDEX part_compatibility_vehicle ON part_compatibilities (vehicle_id)',
  );
  late final Index serviceItemRecord = Index(
    'service_item_record',
    'CREATE INDEX service_item_record ON service_items (service_record_id)',
  );
  late final Index serviceAttachmentRecord = Index(
    'service_attachment_record',
    'CREATE INDEX service_attachment_record ON service_attachments (service_record_id)',
  );
  late final Index repairVehicleDate = Index(
    'repair_vehicle_date',
    'CREATE INDEX repair_vehicle_date ON repair_issues (vehicle_id, identified_date)',
  );
  late final Index repairService = Index(
    'repair_service',
    'CREATE INDEX repair_service ON repair_issues (service_record_id)',
  );
  @override
  Iterable<TableInfo<Table, Object?>> get allTables =>
      allSchemaEntities.whereType<TableInfo<Table, Object?>>();
  @override
  List<DatabaseSchemaEntity> get allSchemaEntities => [
    vehicles,
    odometerReadings,
    appSettings,
    maintenanceTemplates,
    maintenanceSchedules,
    serviceRecords,
    maintenanceEvents,
    maintenanceAdjustments,
    maintenanceSnoozes,
    spareParts,
    partCompatibilities,
    serviceItems,
    serviceAttachments,
    repairIssues,
    odometerVehicleDate,
    maintenanceVehicle,
    maintenanceVehicleTemplate,
    serviceVehicleDate,
    maintenanceEventScheduleDate,
    maintenanceEventService,
    partCompatibilityVehicle,
    serviceItemRecord,
    serviceAttachmentRecord,
    repairVehicleDate,
    repairService,
  ];
  @override
  StreamQueryUpdateRules get streamUpdateRules => const StreamQueryUpdateRules([
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'service_records',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('maintenance_events', kind: UpdateKind.delete)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'maintenance_schedules',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('maintenance_adjustments', kind: UpdateKind.delete)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'maintenance_events',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('maintenance_adjustments', kind: UpdateKind.delete)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'maintenance_schedules',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('maintenance_snoozes', kind: UpdateKind.delete)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'maintenance_events',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('maintenance_snoozes', kind: UpdateKind.delete)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'spare_parts',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('part_compatibilities', kind: UpdateKind.delete)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'service_records',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('service_items', kind: UpdateKind.delete)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'spare_parts',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('service_items', kind: UpdateKind.update)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'service_records',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('service_attachments', kind: UpdateKind.delete)],
    ),
    WritePropagation(
      on: TableUpdateQuery.onTableName(
        'service_records',
        limitUpdateKind: UpdateKind.delete,
      ),
      result: [TableUpdate('repair_issues', kind: UpdateKind.update)],
    ),
  ]);
}

typedef $$VehiclesTableCreateCompanionBuilder = VehiclesCompanion Function({
  required String id,
  required String brand,
  required String model,
  required int year,
  Value<String?> nickname,
  Value<String?> plate,
  Value<String?> transmission,
  Value<int?> engineCapacity,
  Value<String?> fuelType,
  Value<String?> photoPath,
  Value<String?> purchaseDate,
  Value<int?> purchasePrice,
  Value<DateTime?> archivedAt,
  required DateTime createdAt,
  required DateTime updatedAt,
  Value<int> rowid,
});
typedef $$VehiclesTableUpdateCompanionBuilder = VehiclesCompanion Function({
  Value<String> id,
  Value<String> brand,
  Value<String> model,
  Value<int> year,
  Value<String?> nickname,
  Value<String?> plate,
  Value<String?> transmission,
  Value<int?> engineCapacity,
  Value<String?> fuelType,
  Value<String?> photoPath,
  Value<String?> purchaseDate,
  Value<int?> purchasePrice,
  Value<DateTime?> archivedAt,
  Value<DateTime> createdAt,
  Value<DateTime> updatedAt,
  Value<int> rowid,
});

final class $$VehiclesTableReferences
    extends BaseReferences<_$AppDatabase, $VehiclesTable, Vehicle> {
  $$VehiclesTableReferences(super.$_db, super.$_table, super.$_typedResult);

  static MultiTypedResultKey<$OdometerReadingsTable, List<OdometerReading>>
  _odometerReadingsRefsTable(_$AppDatabase db) => MultiTypedResultKey.fromTable(
    db.odometerReadings,
    aliasName: 'vehicles__id__odometer_readings__vehicle_id',
  );

  $$OdometerReadingsTableProcessedTableManager get odometerReadingsRefs {
    final manager = $$OdometerReadingsTableTableManager(
      $_db,
      $_db.odometerReadings,
    ).filter((f) => f.vehicleId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(
      _odometerReadingsRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$AppSettingsTable, List<AppSetting>>
  _appSettingsRefsTable(_$AppDatabase db) => MultiTypedResultKey.fromTable(
    db.appSettings,
    aliasName: 'vehicles__id__app_settings__active_vehicle_id',
  );

  $$AppSettingsTableProcessedTableManager get appSettingsRefs {
    final manager = $$AppSettingsTableTableManager($_db, $_db.appSettings)
        .filter(
          (f) => f.activeVehicleId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(_appSettingsRefsTable($_db));
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<
    $MaintenanceSchedulesTable,
    List<MaintenanceSchedule>
  >
  _maintenanceSchedulesRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.maintenanceSchedules,
        aliasName: 'vehicles__id__maintenance_schedules__vehicle_id',
      );

  $$MaintenanceSchedulesTableProcessedTableManager
  get maintenanceSchedulesRefs {
    final manager = $$MaintenanceSchedulesTableTableManager(
      $_db,
      $_db.maintenanceSchedules,
    ).filter((f) => f.vehicleId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(
      _maintenanceSchedulesRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$ServiceRecordsTable, List<ServiceRecord>>
  _serviceRecordsRefsTable(_$AppDatabase db) => MultiTypedResultKey.fromTable(
    db.serviceRecords,
    aliasName: 'vehicles__id__service_records__vehicle_id',
  );

  $$ServiceRecordsTableProcessedTableManager get serviceRecordsRefs {
    final manager = $$ServiceRecordsTableTableManager(
      $_db,
      $_db.serviceRecords,
    ).filter((f) => f.vehicleId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(_serviceRecordsRefsTable($_db));
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$PartCompatibilitiesTable, List<PartCompatibility>>
  _partCompatibilitiesRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.partCompatibilities,
        aliasName: 'vehicles__id__part_compatibilities__vehicle_id',
      );

  $$PartCompatibilitiesTableProcessedTableManager get partCompatibilitiesRefs {
    final manager = $$PartCompatibilitiesTableTableManager(
      $_db,
      $_db.partCompatibilities,
    ).filter((f) => f.vehicleId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(
      _partCompatibilitiesRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$RepairIssuesTable, List<RepairIssue>>
  _repairIssuesRefsTable(_$AppDatabase db) => MultiTypedResultKey.fromTable(
    db.repairIssues,
    aliasName: 'vehicles__id__repair_issues__vehicle_id',
  );

  $$RepairIssuesTableProcessedTableManager get repairIssuesRefs {
    final manager = $$RepairIssuesTableTableManager(
      $_db,
      $_db.repairIssues,
    ).filter((f) => f.vehicleId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(_repairIssuesRefsTable($_db));
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }
}

class $$VehiclesTableFilterComposer
    extends Composer<_$AppDatabase, $VehiclesTable> {
  $$VehiclesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get brand => $composableBuilder(
    column: $table.brand,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get model => $composableBuilder(
    column: $table.model,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get year => $composableBuilder(
    column: $table.year,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get nickname => $composableBuilder(
    column: $table.nickname,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get plate => $composableBuilder(
    column: $table.plate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get transmission => $composableBuilder(
    column: $table.transmission,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get engineCapacity => $composableBuilder(
    column: $table.engineCapacity,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get fuelType => $composableBuilder(
    column: $table.fuelType,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get photoPath => $composableBuilder(
    column: $table.photoPath,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get purchaseDate => $composableBuilder(
    column: $table.purchaseDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get purchasePrice => $composableBuilder(
    column: $table.purchasePrice,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get archivedAt => $composableBuilder(
    column: $table.archivedAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  Expression<bool> odometerReadingsRefs(
    Expression<bool> Function($$OdometerReadingsTableFilterComposer f) f,
  ) {
    final $$OdometerReadingsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.odometerReadings,
      getReferencedColumn: (t) => t.vehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$OdometerReadingsTableFilterComposer(
            $db: $db,
            $table: $db.odometerReadings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> appSettingsRefs(
    Expression<bool> Function($$AppSettingsTableFilterComposer f) f,
  ) {
    final $$AppSettingsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.appSettings,
      getReferencedColumn: (t) => t.activeVehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$AppSettingsTableFilterComposer(
            $db: $db,
            $table: $db.appSettings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> maintenanceSchedulesRefs(
    Expression<bool> Function($$MaintenanceSchedulesTableFilterComposer f) f,
  ) {
    final $$MaintenanceSchedulesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.maintenanceSchedules,
      getReferencedColumn: (t) => t.vehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceSchedulesTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceSchedules,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> serviceRecordsRefs(
    Expression<bool> Function($$ServiceRecordsTableFilterComposer f) f,
  ) {
    final $$ServiceRecordsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.vehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableFilterComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> partCompatibilitiesRefs(
    Expression<bool> Function($$PartCompatibilitiesTableFilterComposer f) f,
  ) {
    final $$PartCompatibilitiesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.partCompatibilities,
      getReferencedColumn: (t) => t.vehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$PartCompatibilitiesTableFilterComposer(
            $db: $db,
            $table: $db.partCompatibilities,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> repairIssuesRefs(
    Expression<bool> Function($$RepairIssuesTableFilterComposer f) f,
  ) {
    final $$RepairIssuesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.repairIssues,
      getReferencedColumn: (t) => t.vehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$RepairIssuesTableFilterComposer(
            $db: $db,
            $table: $db.repairIssues,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$VehiclesTableOrderingComposer
    extends Composer<_$AppDatabase, $VehiclesTable> {
  $$VehiclesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get brand => $composableBuilder(
    column: $table.brand,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get model => $composableBuilder(
    column: $table.model,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get year => $composableBuilder(
    column: $table.year,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get nickname => $composableBuilder(
    column: $table.nickname,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get plate => $composableBuilder(
    column: $table.plate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get transmission => $composableBuilder(
    column: $table.transmission,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get engineCapacity => $composableBuilder(
    column: $table.engineCapacity,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get fuelType => $composableBuilder(
    column: $table.fuelType,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get photoPath => $composableBuilder(
    column: $table.photoPath,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get purchaseDate => $composableBuilder(
    column: $table.purchaseDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get purchasePrice => $composableBuilder(
    column: $table.purchasePrice,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get archivedAt => $composableBuilder(
    column: $table.archivedAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$VehiclesTableAnnotationComposer
    extends Composer<_$AppDatabase, $VehiclesTable> {
  $$VehiclesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get brand =>
      $composableBuilder(column: $table.brand, builder: (column) => column);

  GeneratedColumn<String> get model =>
      $composableBuilder(column: $table.model, builder: (column) => column);

  GeneratedColumn<int> get year =>
      $composableBuilder(column: $table.year, builder: (column) => column);

  GeneratedColumn<String> get nickname =>
      $composableBuilder(column: $table.nickname, builder: (column) => column);

  GeneratedColumn<String> get plate =>
      $composableBuilder(column: $table.plate, builder: (column) => column);

  GeneratedColumn<String> get transmission => $composableBuilder(
    column: $table.transmission,
    builder: (column) => column,
  );

  GeneratedColumn<int> get engineCapacity => $composableBuilder(
    column: $table.engineCapacity,
    builder: (column) => column,
  );

  GeneratedColumn<String> get fuelType =>
      $composableBuilder(column: $table.fuelType, builder: (column) => column);

  GeneratedColumn<String> get photoPath =>
      $composableBuilder(column: $table.photoPath, builder: (column) => column);

  GeneratedColumn<String> get purchaseDate => $composableBuilder(
    column: $table.purchaseDate,
    builder: (column) => column,
  );

  GeneratedColumn<int> get purchasePrice => $composableBuilder(
    column: $table.purchasePrice,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get archivedAt => $composableBuilder(
    column: $table.archivedAt,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  Expression<T> odometerReadingsRefs<T extends Object>(
    Expression<T> Function($$OdometerReadingsTableAnnotationComposer a) f,
  ) {
    final $$OdometerReadingsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.odometerReadings,
      getReferencedColumn: (t) => t.vehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$OdometerReadingsTableAnnotationComposer(
            $db: $db,
            $table: $db.odometerReadings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<T> appSettingsRefs<T extends Object>(
    Expression<T> Function($$AppSettingsTableAnnotationComposer a) f,
  ) {
    final $$AppSettingsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.appSettings,
      getReferencedColumn: (t) => t.activeVehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$AppSettingsTableAnnotationComposer(
            $db: $db,
            $table: $db.appSettings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<T> maintenanceSchedulesRefs<T extends Object>(
    Expression<T> Function($$MaintenanceSchedulesTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceSchedulesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceSchedules,
          getReferencedColumn: (t) => t.vehicleId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSchedulesTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceSchedules,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<T> serviceRecordsRefs<T extends Object>(
    Expression<T> Function($$ServiceRecordsTableAnnotationComposer a) f,
  ) {
    final $$ServiceRecordsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.vehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableAnnotationComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<T> partCompatibilitiesRefs<T extends Object>(
    Expression<T> Function($$PartCompatibilitiesTableAnnotationComposer a) f,
  ) {
    final $$PartCompatibilitiesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.partCompatibilities,
          getReferencedColumn: (t) => t.vehicleId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$PartCompatibilitiesTableAnnotationComposer(
                $db: $db,
                $table: $db.partCompatibilities,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<T> repairIssuesRefs<T extends Object>(
    Expression<T> Function($$RepairIssuesTableAnnotationComposer a) f,
  ) {
    final $$RepairIssuesTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.repairIssues,
      getReferencedColumn: (t) => t.vehicleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$RepairIssuesTableAnnotationComposer(
            $db: $db,
            $table: $db.repairIssues,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$VehiclesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $VehiclesTable,
          Vehicle,
          $$VehiclesTableFilterComposer,
          $$VehiclesTableOrderingComposer,
          $$VehiclesTableAnnotationComposer,
          $$VehiclesTableCreateCompanionBuilder,
          $$VehiclesTableUpdateCompanionBuilder,
          (Vehicle, $$VehiclesTableReferences),
          Vehicle,
          PrefetchHooks Function({
            bool odometerReadingsRefs,
            bool appSettingsRefs,
            bool maintenanceSchedulesRefs,
            bool serviceRecordsRefs,
            bool partCompatibilitiesRefs,
            bool repairIssuesRefs,
          })
        > {
  $$VehiclesTableTableManager(_$AppDatabase db, $VehiclesTable table)
    : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$VehiclesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$VehiclesTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$VehiclesTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> brand = const Value.absent(),
                Value<String> model = const Value.absent(),
                Value<int> year = const Value.absent(),
                Value<String?> nickname = const Value.absent(),
                Value<String?> plate = const Value.absent(),
                Value<String?> transmission = const Value.absent(),
                Value<int?> engineCapacity = const Value.absent(),
                Value<String?> fuelType = const Value.absent(),
                Value<String?> photoPath = const Value.absent(),
                Value<String?> purchaseDate = const Value.absent(),
                Value<int?> purchasePrice = const Value.absent(),
                Value<DateTime?> archivedAt = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => VehiclesCompanion(
                id: id,
                brand: brand,
                model: model,
                year: year,
                nickname: nickname,
                plate: plate,
                transmission: transmission,
                engineCapacity: engineCapacity,
                fuelType: fuelType,
                photoPath: photoPath,
                purchaseDate: purchaseDate,
                purchasePrice: purchasePrice,
                archivedAt: archivedAt,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String brand,
                required String model,
                required int year,
                Value<String?> nickname = const Value.absent(),
                Value<String?> plate = const Value.absent(),
                Value<String?> transmission = const Value.absent(),
                Value<int?> engineCapacity = const Value.absent(),
                Value<String?> fuelType = const Value.absent(),
                Value<String?> photoPath = const Value.absent(),
                Value<String?> purchaseDate = const Value.absent(),
                Value<int?> purchasePrice = const Value.absent(),
                Value<DateTime?> archivedAt = const Value.absent(),
                required DateTime createdAt,
                required DateTime updatedAt,
                Value<int> rowid = const Value.absent(),
              }) => VehiclesCompanion.insert(
                id: id,
                brand: brand,
                model: model,
                year: year,
                nickname: nickname,
                plate: plate,
                transmission: transmission,
                engineCapacity: engineCapacity,
                fuelType: fuelType,
                photoPath: photoPath,
                purchaseDate: purchaseDate,
                purchasePrice: purchasePrice,
                archivedAt: archivedAt,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$VehiclesTable, Vehicle>(table),
                  $$VehiclesTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({
                odometerReadingsRefs = false,
                appSettingsRefs = false,
                maintenanceSchedulesRefs = false,
                serviceRecordsRefs = false,
                partCompatibilitiesRefs = false,
                repairIssuesRefs = false,
              }) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [
                    if (odometerReadingsRefs) db.odometerReadings,
                    if (appSettingsRefs) db.appSettings,
                    if (maintenanceSchedulesRefs) db.maintenanceSchedules,
                    if (serviceRecordsRefs) db.serviceRecords,
                    if (partCompatibilitiesRefs) db.partCompatibilities,
                    if (repairIssuesRefs) db.repairIssues,
                  ],
                  addJoins: null,
                  getPrefetchedDataCallback: (items) async {
                    return [
                      if (odometerReadingsRefs)
                        await $_getPrefetchedDataByColumns<
                          Vehicle,
                          $VehiclesTable,
                          OdometerReading,
                          $OdometerReadingsTable
                        >(
                          currentTable: table,
                          referencedTable: $$VehiclesTableReferences
                              ._odometerReadingsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$VehiclesTableReferences(
                                db,
                                table,
                                p0,
                              ).odometerReadingsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'vehicle_id',
                          typedResults: items,
                        ),
                      if (appSettingsRefs)
                        await $_getPrefetchedDataByColumns<
                          Vehicle,
                          $VehiclesTable,
                          AppSetting,
                          $AppSettingsTable
                        >(
                          currentTable: table,
                          referencedTable: $$VehiclesTableReferences
                              ._appSettingsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$VehiclesTableReferences(
                                db,
                                table,
                                p0,
                              ).appSettingsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'active_vehicle_id',
                          typedResults: items,
                        ),
                      if (maintenanceSchedulesRefs)
                        await $_getPrefetchedDataByColumns<
                          Vehicle,
                          $VehiclesTable,
                          MaintenanceSchedule,
                          $MaintenanceSchedulesTable
                        >(
                          currentTable: table,
                          referencedTable: $$VehiclesTableReferences
                              ._maintenanceSchedulesRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$VehiclesTableReferences(
                                db,
                                table,
                                p0,
                              ).maintenanceSchedulesRefs,
                          currentColumn: 'id',
                          referencedColumn: 'vehicle_id',
                          typedResults: items,
                        ),
                      if (serviceRecordsRefs)
                        await $_getPrefetchedDataByColumns<
                          Vehicle,
                          $VehiclesTable,
                          ServiceRecord,
                          $ServiceRecordsTable
                        >(
                          currentTable: table,
                          referencedTable: $$VehiclesTableReferences
                              ._serviceRecordsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$VehiclesTableReferences(
                                db,
                                table,
                                p0,
                              ).serviceRecordsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'vehicle_id',
                          typedResults: items,
                        ),
                      if (partCompatibilitiesRefs)
                        await $_getPrefetchedDataByColumns<
                          Vehicle,
                          $VehiclesTable,
                          PartCompatibility,
                          $PartCompatibilitiesTable
                        >(
                          currentTable: table,
                          referencedTable: $$VehiclesTableReferences
                              ._partCompatibilitiesRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$VehiclesTableReferences(
                                db,
                                table,
                                p0,
                              ).partCompatibilitiesRefs,
                          currentColumn: 'id',
                          referencedColumn: 'vehicle_id',
                          typedResults: items,
                        ),
                      if (repairIssuesRefs)
                        await $_getPrefetchedDataByColumns<
                          Vehicle,
                          $VehiclesTable,
                          RepairIssue,
                          $RepairIssuesTable
                        >(
                          currentTable: table,
                          referencedTable: $$VehiclesTableReferences
                              ._repairIssuesRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$VehiclesTableReferences(
                                db,
                                table,
                                p0,
                              ).repairIssuesRefs,
                          currentColumn: 'id',
                          referencedColumn: 'vehicle_id',
                          typedResults: items,
                        ),
                    ];
                  },
                );
              },
        ),
      );
}

typedef $$VehiclesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $VehiclesTable,
      Vehicle,
      $$VehiclesTableFilterComposer,
      $$VehiclesTableOrderingComposer,
      $$VehiclesTableAnnotationComposer,
      $$VehiclesTableCreateCompanionBuilder,
      $$VehiclesTableUpdateCompanionBuilder,
      (Vehicle, $$VehiclesTableReferences),
      Vehicle,
      PrefetchHooks Function({
        bool odometerReadingsRefs,
        bool appSettingsRefs,
        bool maintenanceSchedulesRefs,
        bool serviceRecordsRefs,
        bool partCompatibilitiesRefs,
        bool repairIssuesRefs,
      })
    >;
typedef $$OdometerReadingsTableCreateCompanionBuilder =
    OdometerReadingsCompanion Function({
      required String id,
      required String vehicleId,
      required int readingKm,
      required String readingDate,
      required int sequence,
      Value<String> source,
      Value<String?> notes,
      required DateTime createdAt,
      required DateTime updatedAt,
      Value<int> rowid,
    });
typedef $$OdometerReadingsTableUpdateCompanionBuilder =
    OdometerReadingsCompanion Function({
      Value<String> id,
      Value<String> vehicleId,
      Value<int> readingKm,
      Value<String> readingDate,
      Value<int> sequence,
      Value<String> source,
      Value<String?> notes,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<int> rowid,
    });

final class $$OdometerReadingsTableReferences
    extends
        BaseReferences<_$AppDatabase, $OdometerReadingsTable, OdometerReading> {
  $$OdometerReadingsTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static $VehiclesTable _vehicleIdTable(_$AppDatabase db) =>
      db.vehicles.createAlias('odometer_readings__vehicle_id__vehicles__id');

  $$VehiclesTableProcessedTableManager get vehicleId {
    final $_column = $_itemColumn<String>('vehicle_id')!;

    final manager = $$VehiclesTableTableManager(
      $_db,
      $_db.vehicles,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_vehicleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static MultiTypedResultKey<$ServiceRecordsTable, List<ServiceRecord>>
  _serviceRecordsRefsTable(_$AppDatabase db) => MultiTypedResultKey.fromTable(
    db.serviceRecords,
    aliasName: 'odometer_readings__id__service_records__odometer_reading_id',
  );

  $$ServiceRecordsTableProcessedTableManager get serviceRecordsRefs {
    final manager = $$ServiceRecordsTableTableManager($_db, $_db.serviceRecords)
        .filter(
          (f) => f.odometerReadingId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(_serviceRecordsRefsTable($_db));
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$MaintenanceEventsTable, List<MaintenanceEvent>>
  _maintenanceEventsRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.maintenanceEvents,
        aliasName:
            'odometer_readings__id__maintenance_events__odometer_reading_id',
      );

  $$MaintenanceEventsTableProcessedTableManager get maintenanceEventsRefs {
    final manager =
        $$MaintenanceEventsTableTableManager(
          $_db,
          $_db.maintenanceEvents,
        ).filter(
          (f) => f.odometerReadingId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(
      _maintenanceEventsRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }
}

class $$OdometerReadingsTableFilterComposer
    extends Composer<_$AppDatabase, $OdometerReadingsTable> {
  $$OdometerReadingsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get readingKm => $composableBuilder(
    column: $table.readingKm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get readingDate => $composableBuilder(
    column: $table.readingDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get sequence => $composableBuilder(
    column: $table.sequence,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get source => $composableBuilder(
    column: $table.source,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  $$VehiclesTableFilterComposer get vehicleId {
    final $$VehiclesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableFilterComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  Expression<bool> serviceRecordsRefs(
    Expression<bool> Function($$ServiceRecordsTableFilterComposer f) f,
  ) {
    final $$ServiceRecordsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.odometerReadingId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableFilterComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> maintenanceEventsRefs(
    Expression<bool> Function($$MaintenanceEventsTableFilterComposer f) f,
  ) {
    final $$MaintenanceEventsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.maintenanceEvents,
      getReferencedColumn: (t) => t.odometerReadingId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceEventsTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceEvents,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$OdometerReadingsTableOrderingComposer
    extends Composer<_$AppDatabase, $OdometerReadingsTable> {
  $$OdometerReadingsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get readingKm => $composableBuilder(
    column: $table.readingKm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get readingDate => $composableBuilder(
    column: $table.readingDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get sequence => $composableBuilder(
    column: $table.sequence,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get source => $composableBuilder(
    column: $table.source,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  $$VehiclesTableOrderingComposer get vehicleId {
    final $$VehiclesTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableOrderingComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$OdometerReadingsTableAnnotationComposer
    extends Composer<_$AppDatabase, $OdometerReadingsTable> {
  $$OdometerReadingsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<int> get readingKm =>
      $composableBuilder(column: $table.readingKm, builder: (column) => column);

  GeneratedColumn<String> get readingDate => $composableBuilder(
    column: $table.readingDate,
    builder: (column) => column,
  );

  GeneratedColumn<int> get sequence =>
      $composableBuilder(column: $table.sequence, builder: (column) => column);

  GeneratedColumn<String> get source =>
      $composableBuilder(column: $table.source, builder: (column) => column);

  GeneratedColumn<String> get notes =>
      $composableBuilder(column: $table.notes, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  $$VehiclesTableAnnotationComposer get vehicleId {
    final $$VehiclesTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableAnnotationComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  Expression<T> serviceRecordsRefs<T extends Object>(
    Expression<T> Function($$ServiceRecordsTableAnnotationComposer a) f,
  ) {
    final $$ServiceRecordsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.odometerReadingId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableAnnotationComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<T> maintenanceEventsRefs<T extends Object>(
    Expression<T> Function($$MaintenanceEventsTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceEventsTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceEvents,
          getReferencedColumn: (t) => t.odometerReadingId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceEventsTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceEvents,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }
}

class $$OdometerReadingsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $OdometerReadingsTable,
          OdometerReading,
          $$OdometerReadingsTableFilterComposer,
          $$OdometerReadingsTableOrderingComposer,
          $$OdometerReadingsTableAnnotationComposer,
          $$OdometerReadingsTableCreateCompanionBuilder,
          $$OdometerReadingsTableUpdateCompanionBuilder,
          (OdometerReading, $$OdometerReadingsTableReferences),
          OdometerReading,
          PrefetchHooks Function({
            bool vehicleId,
            bool serviceRecordsRefs,
            bool maintenanceEventsRefs,
          })
        > {
  $$OdometerReadingsTableTableManager(
    _$AppDatabase db,
    $OdometerReadingsTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$OdometerReadingsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$OdometerReadingsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$OdometerReadingsTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> vehicleId = const Value.absent(),
                Value<int> readingKm = const Value.absent(),
                Value<String> readingDate = const Value.absent(),
                Value<int> sequence = const Value.absent(),
                Value<String> source = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => OdometerReadingsCompanion(
                id: id,
                vehicleId: vehicleId,
                readingKm: readingKm,
                readingDate: readingDate,
                sequence: sequence,
                source: source,
                notes: notes,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String vehicleId,
                required int readingKm,
                required String readingDate,
                required int sequence,
                Value<String> source = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                required DateTime createdAt,
                required DateTime updatedAt,
                Value<int> rowid = const Value.absent(),
              }) => OdometerReadingsCompanion.insert(
                id: id,
                vehicleId: vehicleId,
                readingKm: readingKm,
                readingDate: readingDate,
                sequence: sequence,
                source: source,
                notes: notes,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$OdometerReadingsTable, OdometerReading>(table),
                  $$OdometerReadingsTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({
                vehicleId = false,
                serviceRecordsRefs = false,
                maintenanceEventsRefs = false,
              }) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [
                    if (serviceRecordsRefs) db.serviceRecords,
                    if (maintenanceEventsRefs) db.maintenanceEvents,
                  ],
                  addJoins:
                      <
                        T extends TableManagerState<
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic
                        >
                      >(state) {
                        if (vehicleId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.vehicleId,
                            referencedTable: $$OdometerReadingsTableReferences
                                ._vehicleIdTable(db),
                            referencedColumn: $$OdometerReadingsTableReferences
                                ._vehicleIdTable(db)
                                .id,
                          ) as T;
                        }

                        return state;
                      },
                  getPrefetchedDataCallback: (items) async {
                    return [
                      if (serviceRecordsRefs)
                        await $_getPrefetchedDataByColumns<
                          OdometerReading,
                          $OdometerReadingsTable,
                          ServiceRecord,
                          $ServiceRecordsTable
                        >(
                          currentTable: table,
                          referencedTable: $$OdometerReadingsTableReferences
                              ._serviceRecordsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$OdometerReadingsTableReferences(
                                db,
                                table,
                                p0,
                              ).serviceRecordsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'odometer_reading_id',
                          typedResults: items,
                        ),
                      if (maintenanceEventsRefs)
                        await $_getPrefetchedDataByColumns<
                          OdometerReading,
                          $OdometerReadingsTable,
                          MaintenanceEvent,
                          $MaintenanceEventsTable
                        >(
                          currentTable: table,
                          referencedTable: $$OdometerReadingsTableReferences
                              ._maintenanceEventsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$OdometerReadingsTableReferences(
                                db,
                                table,
                                p0,
                              ).maintenanceEventsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'odometer_reading_id',
                          typedResults: items,
                        ),
                    ];
                  },
                );
              },
        ),
      );
}

typedef $$OdometerReadingsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $OdometerReadingsTable,
      OdometerReading,
      $$OdometerReadingsTableFilterComposer,
      $$OdometerReadingsTableOrderingComposer,
      $$OdometerReadingsTableAnnotationComposer,
      $$OdometerReadingsTableCreateCompanionBuilder,
      $$OdometerReadingsTableUpdateCompanionBuilder,
      (OdometerReading, $$OdometerReadingsTableReferences),
      OdometerReading,
      PrefetchHooks Function({
        bool vehicleId,
        bool serviceRecordsRefs,
        bool maintenanceEventsRefs,
      })
    >;
typedef $$AppSettingsTableCreateCompanionBuilder =
    AppSettingsCompanion Function({
      required String id,
      Value<String> theme,
      required DateTime updatedAt,
      Value<String?> activeVehicleId,
      Value<int> rowid,
    });
typedef $$AppSettingsTableUpdateCompanionBuilder =
    AppSettingsCompanion Function({
      Value<String> id,
      Value<String> theme,
      Value<DateTime> updatedAt,
      Value<String?> activeVehicleId,
      Value<int> rowid,
    });

final class $$AppSettingsTableReferences
    extends BaseReferences<_$AppDatabase, $AppSettingsTable, AppSetting> {
  $$AppSettingsTableReferences(super.$_db, super.$_table, super.$_typedResult);

  static $VehiclesTable _activeVehicleIdTable(_$AppDatabase db) =>
      db.vehicles.createAlias('app_settings__active_vehicle_id__vehicles__id');

  $$VehiclesTableProcessedTableManager? get activeVehicleId {
    final $_column = $_itemColumn<String>('active_vehicle_id');
    if ($_column == null) return null;
    final manager = $$VehiclesTableTableManager(
      $_db,
      $_db.vehicles,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_activeVehicleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }
}

class $$AppSettingsTableFilterComposer
    extends Composer<_$AppDatabase, $AppSettingsTable> {
  $$AppSettingsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get theme => $composableBuilder(
    column: $table.theme,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  $$VehiclesTableFilterComposer get activeVehicleId {
    final $$VehiclesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.activeVehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableFilterComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$AppSettingsTableOrderingComposer
    extends Composer<_$AppDatabase, $AppSettingsTable> {
  $$AppSettingsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get theme => $composableBuilder(
    column: $table.theme,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  $$VehiclesTableOrderingComposer get activeVehicleId {
    final $$VehiclesTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.activeVehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableOrderingComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$AppSettingsTableAnnotationComposer
    extends Composer<_$AppDatabase, $AppSettingsTable> {
  $$AppSettingsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get theme =>
      $composableBuilder(column: $table.theme, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  $$VehiclesTableAnnotationComposer get activeVehicleId {
    final $$VehiclesTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.activeVehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableAnnotationComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$AppSettingsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $AppSettingsTable,
          AppSetting,
          $$AppSettingsTableFilterComposer,
          $$AppSettingsTableOrderingComposer,
          $$AppSettingsTableAnnotationComposer,
          $$AppSettingsTableCreateCompanionBuilder,
          $$AppSettingsTableUpdateCompanionBuilder,
          (AppSetting, $$AppSettingsTableReferences),
          AppSetting,
          PrefetchHooks Function({bool activeVehicleId})
        > {
  $$AppSettingsTableTableManager(_$AppDatabase db, $AppSettingsTable table)
    : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$AppSettingsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$AppSettingsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$AppSettingsTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> theme = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<String?> activeVehicleId = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => AppSettingsCompanion(
                id: id,
                theme: theme,
                updatedAt: updatedAt,
                activeVehicleId: activeVehicleId,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                Value<String> theme = const Value.absent(),
                required DateTime updatedAt,
                Value<String?> activeVehicleId = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => AppSettingsCompanion.insert(
                id: id,
                theme: theme,
                updatedAt: updatedAt,
                activeVehicleId: activeVehicleId,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$AppSettingsTable, AppSetting>(table),
                  $$AppSettingsTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: ({activeVehicleId = false}) {
            return PrefetchHooks(
              db: db,
              explicitlyWatchedTables: [],
              addJoins:
                  <
                    T extends TableManagerState<
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic
                    >
                  >(state) {
                    if (activeVehicleId) {
                      state = state.withJoin(
                        currentTable: table,
                        currentColumn: table.activeVehicleId,
                        referencedTable: $$AppSettingsTableReferences
                            ._activeVehicleIdTable(db),
                        referencedColumn: $$AppSettingsTableReferences
                            ._activeVehicleIdTable(db)
                            .id,
                      ) as T;
                    }

                    return state;
                  },
              getPrefetchedDataCallback: (items) async {
                return [];
              },
            );
          },
        ),
      );
}

typedef $$AppSettingsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $AppSettingsTable,
      AppSetting,
      $$AppSettingsTableFilterComposer,
      $$AppSettingsTableOrderingComposer,
      $$AppSettingsTableAnnotationComposer,
      $$AppSettingsTableCreateCompanionBuilder,
      $$AppSettingsTableUpdateCompanionBuilder,
      (AppSetting, $$AppSettingsTableReferences),
      AppSetting,
      PrefetchHooks Function({bool activeVehicleId})
    >;
typedef $$MaintenanceTemplatesTableCreateCompanionBuilder =
    MaintenanceTemplatesCompanion Function({
      required String id,
      required String name,
      Value<int?> intervalKm,
      Value<int?> intervalValue,
      Value<String?> intervalUnit,
      Value<int> warningKm,
      Value<int> warningDays,
      Value<int> rowid,
    });
typedef $$MaintenanceTemplatesTableUpdateCompanionBuilder =
    MaintenanceTemplatesCompanion Function({
      Value<String> id,
      Value<String> name,
      Value<int?> intervalKm,
      Value<int?> intervalValue,
      Value<String?> intervalUnit,
      Value<int> warningKm,
      Value<int> warningDays,
      Value<int> rowid,
    });

final class $$MaintenanceTemplatesTableReferences
    extends
        BaseReferences<
          _$AppDatabase,
          $MaintenanceTemplatesTable,
          MaintenanceTemplate
        > {
  $$MaintenanceTemplatesTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static MultiTypedResultKey<
    $MaintenanceSchedulesTable,
    List<MaintenanceSchedule>
  >
  _maintenanceSchedulesRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.maintenanceSchedules,
        aliasName:
            'maintenance_templates__id__maintenance_schedules__template_id',
      );

  $$MaintenanceSchedulesTableProcessedTableManager
  get maintenanceSchedulesRefs {
    final manager = $$MaintenanceSchedulesTableTableManager(
      $_db,
      $_db.maintenanceSchedules,
    ).filter((f) => f.templateId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(
      _maintenanceSchedulesRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }
}

class $$MaintenanceTemplatesTableFilterComposer
    extends Composer<_$AppDatabase, $MaintenanceTemplatesTable> {
  $$MaintenanceTemplatesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get name => $composableBuilder(
    column: $table.name,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get intervalKm => $composableBuilder(
    column: $table.intervalKm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get intervalValue => $composableBuilder(
    column: $table.intervalValue,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get intervalUnit => $composableBuilder(
    column: $table.intervalUnit,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get warningKm => $composableBuilder(
    column: $table.warningKm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get warningDays => $composableBuilder(
    column: $table.warningDays,
    builder: (column) => ColumnFilters(column),
  );

  Expression<bool> maintenanceSchedulesRefs(
    Expression<bool> Function($$MaintenanceSchedulesTableFilterComposer f) f,
  ) {
    final $$MaintenanceSchedulesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.maintenanceSchedules,
      getReferencedColumn: (t) => t.templateId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceSchedulesTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceSchedules,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$MaintenanceTemplatesTableOrderingComposer
    extends Composer<_$AppDatabase, $MaintenanceTemplatesTable> {
  $$MaintenanceTemplatesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get name => $composableBuilder(
    column: $table.name,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get intervalKm => $composableBuilder(
    column: $table.intervalKm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get intervalValue => $composableBuilder(
    column: $table.intervalValue,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get intervalUnit => $composableBuilder(
    column: $table.intervalUnit,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get warningKm => $composableBuilder(
    column: $table.warningKm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get warningDays => $composableBuilder(
    column: $table.warningDays,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$MaintenanceTemplatesTableAnnotationComposer
    extends Composer<_$AppDatabase, $MaintenanceTemplatesTable> {
  $$MaintenanceTemplatesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get name =>
      $composableBuilder(column: $table.name, builder: (column) => column);

  GeneratedColumn<int> get intervalKm => $composableBuilder(
    column: $table.intervalKm,
    builder: (column) => column,
  );

  GeneratedColumn<int> get intervalValue => $composableBuilder(
    column: $table.intervalValue,
    builder: (column) => column,
  );

  GeneratedColumn<String> get intervalUnit => $composableBuilder(
    column: $table.intervalUnit,
    builder: (column) => column,
  );

  GeneratedColumn<int> get warningKm =>
      $composableBuilder(column: $table.warningKm, builder: (column) => column);

  GeneratedColumn<int> get warningDays => $composableBuilder(
    column: $table.warningDays,
    builder: (column) => column,
  );

  Expression<T> maintenanceSchedulesRefs<T extends Object>(
    Expression<T> Function($$MaintenanceSchedulesTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceSchedulesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceSchedules,
          getReferencedColumn: (t) => t.templateId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSchedulesTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceSchedules,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }
}

class $$MaintenanceTemplatesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $MaintenanceTemplatesTable,
          MaintenanceTemplate,
          $$MaintenanceTemplatesTableFilterComposer,
          $$MaintenanceTemplatesTableOrderingComposer,
          $$MaintenanceTemplatesTableAnnotationComposer,
          $$MaintenanceTemplatesTableCreateCompanionBuilder,
          $$MaintenanceTemplatesTableUpdateCompanionBuilder,
          (MaintenanceTemplate, $$MaintenanceTemplatesTableReferences),
          MaintenanceTemplate,
          PrefetchHooks Function({bool maintenanceSchedulesRefs})
        > {
  $$MaintenanceTemplatesTableTableManager(
    _$AppDatabase db,
    $MaintenanceTemplatesTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$MaintenanceTemplatesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$MaintenanceTemplatesTableOrderingComposer(
                $db: db,
                $table: table,
              ),
          createComputedFieldComposer: () =>
              $$MaintenanceTemplatesTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> name = const Value.absent(),
                Value<int?> intervalKm = const Value.absent(),
                Value<int?> intervalValue = const Value.absent(),
                Value<String?> intervalUnit = const Value.absent(),
                Value<int> warningKm = const Value.absent(),
                Value<int> warningDays = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceTemplatesCompanion(
                id: id,
                name: name,
                intervalKm: intervalKm,
                intervalValue: intervalValue,
                intervalUnit: intervalUnit,
                warningKm: warningKm,
                warningDays: warningDays,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String name,
                Value<int?> intervalKm = const Value.absent(),
                Value<int?> intervalValue = const Value.absent(),
                Value<String?> intervalUnit = const Value.absent(),
                Value<int> warningKm = const Value.absent(),
                Value<int> warningDays = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceTemplatesCompanion.insert(
                id: id,
                name: name,
                intervalKm: intervalKm,
                intervalValue: intervalValue,
                intervalUnit: intervalUnit,
                warningKm: warningKm,
                warningDays: warningDays,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$MaintenanceTemplatesTable, MaintenanceTemplate>(
                    table,
                  ),
                  $$MaintenanceTemplatesTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: ({maintenanceSchedulesRefs = false}) {
            return PrefetchHooks(
              db: db,
              explicitlyWatchedTables: [
                if (maintenanceSchedulesRefs) db.maintenanceSchedules,
              ],
              addJoins: null,
              getPrefetchedDataCallback: (items) async {
                return [
                  if (maintenanceSchedulesRefs)
                    await $_getPrefetchedDataByColumns<
                      MaintenanceTemplate,
                      $MaintenanceTemplatesTable,
                      MaintenanceSchedule,
                      $MaintenanceSchedulesTable
                    >(
                      currentTable: table,
                      referencedTable: $$MaintenanceTemplatesTableReferences
                          ._maintenanceSchedulesRefsTable(db),
                      managerFromTypedResult: (p0) =>
                          $$MaintenanceTemplatesTableReferences(
                            db,
                            table,
                            p0,
                          ).maintenanceSchedulesRefs,
                      currentColumn: 'id',
                      referencedColumn: 'template_id',
                      typedResults: items,
                    ),
                ];
              },
            );
          },
        ),
      );
}

typedef $$MaintenanceTemplatesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $MaintenanceTemplatesTable,
      MaintenanceTemplate,
      $$MaintenanceTemplatesTableFilterComposer,
      $$MaintenanceTemplatesTableOrderingComposer,
      $$MaintenanceTemplatesTableAnnotationComposer,
      $$MaintenanceTemplatesTableCreateCompanionBuilder,
      $$MaintenanceTemplatesTableUpdateCompanionBuilder,
      (MaintenanceTemplate, $$MaintenanceTemplatesTableReferences),
      MaintenanceTemplate,
      PrefetchHooks Function({bool maintenanceSchedulesRefs})
    >;
typedef $$MaintenanceSchedulesTableCreateCompanionBuilder =
    MaintenanceSchedulesCompanion Function({
      required String id,
      required String vehicleId,
      required String name,
      Value<int?> intervalKm,
      Value<int?> intervalValue,
      Value<String?> intervalUnit,
      Value<String?> initialDate,
      Value<int?> initialKm,
      Value<int> warningKm,
      Value<int> warningDays,
      Value<bool> enabled,
      required DateTime createdAt,
      required DateTime updatedAt,
      Value<String?> templateId,
      Value<int> rowid,
    });
typedef $$MaintenanceSchedulesTableUpdateCompanionBuilder =
    MaintenanceSchedulesCompanion Function({
      Value<String> id,
      Value<String> vehicleId,
      Value<String> name,
      Value<int?> intervalKm,
      Value<int?> intervalValue,
      Value<String?> intervalUnit,
      Value<String?> initialDate,
      Value<int?> initialKm,
      Value<int> warningKm,
      Value<int> warningDays,
      Value<bool> enabled,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<String?> templateId,
      Value<int> rowid,
    });

final class $$MaintenanceSchedulesTableReferences
    extends
        BaseReferences<
          _$AppDatabase,
          $MaintenanceSchedulesTable,
          MaintenanceSchedule
        > {
  $$MaintenanceSchedulesTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static $VehiclesTable _vehicleIdTable(_$AppDatabase db) => db.vehicles
      .createAlias('maintenance_schedules__vehicle_id__vehicles__id');

  $$VehiclesTableProcessedTableManager get vehicleId {
    final $_column = $_itemColumn<String>('vehicle_id')!;

    final manager = $$VehiclesTableTableManager(
      $_db,
      $_db.vehicles,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_vehicleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $MaintenanceTemplatesTable _templateIdTable(_$AppDatabase db) =>
      db.maintenanceTemplates.createAlias(
        'maintenance_schedules__template_id__maintenance_templates__id',
      );

  $$MaintenanceTemplatesTableProcessedTableManager? get templateId {
    final $_column = $_itemColumn<String>('template_id');
    if ($_column == null) return null;
    final manager = $$MaintenanceTemplatesTableTableManager(
      $_db,
      $_db.maintenanceTemplates,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_templateIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static MultiTypedResultKey<$MaintenanceEventsTable, List<MaintenanceEvent>>
  _maintenanceEventsRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.maintenanceEvents,
        aliasName: 'maintenance_schedules__id__maintenance_events__schedule_id',
      );

  $$MaintenanceEventsTableProcessedTableManager get maintenanceEventsRefs {
    final manager = $$MaintenanceEventsTableTableManager(
      $_db,
      $_db.maintenanceEvents,
    ).filter((f) => f.scheduleId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(
      _maintenanceEventsRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<
    $MaintenanceAdjustmentsTable,
    List<MaintenanceAdjustment>
  >
  _maintenanceAdjustmentsRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.maintenanceAdjustments,
        aliasName:
            'maintenance_schedules__id__maintenance_adjustments__schedule_id',
      );

  $$MaintenanceAdjustmentsTableProcessedTableManager
  get maintenanceAdjustmentsRefs {
    final manager = $$MaintenanceAdjustmentsTableTableManager(
      $_db,
      $_db.maintenanceAdjustments,
    ).filter((f) => f.scheduleId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(
      _maintenanceAdjustmentsRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$MaintenanceSnoozesTable, List<MaintenanceSnooze>>
  _maintenanceSnoozesRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.maintenanceSnoozes,
        aliasName:
            'maintenance_schedules__id__maintenance_snoozes__schedule_id',
      );

  $$MaintenanceSnoozesTableProcessedTableManager get maintenanceSnoozesRefs {
    final manager = $$MaintenanceSnoozesTableTableManager(
      $_db,
      $_db.maintenanceSnoozes,
    ).filter((f) => f.scheduleId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(
      _maintenanceSnoozesRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }
}

class $$MaintenanceSchedulesTableFilterComposer
    extends Composer<_$AppDatabase, $MaintenanceSchedulesTable> {
  $$MaintenanceSchedulesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get name => $composableBuilder(
    column: $table.name,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get intervalKm => $composableBuilder(
    column: $table.intervalKm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get intervalValue => $composableBuilder(
    column: $table.intervalValue,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get intervalUnit => $composableBuilder(
    column: $table.intervalUnit,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get initialDate => $composableBuilder(
    column: $table.initialDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get initialKm => $composableBuilder(
    column: $table.initialKm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get warningKm => $composableBuilder(
    column: $table.warningKm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get warningDays => $composableBuilder(
    column: $table.warningDays,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<bool> get enabled => $composableBuilder(
    column: $table.enabled,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  $$VehiclesTableFilterComposer get vehicleId {
    final $$VehiclesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableFilterComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$MaintenanceTemplatesTableFilterComposer get templateId {
    final $$MaintenanceTemplatesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.templateId,
      referencedTable: $db.maintenanceTemplates,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceTemplatesTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceTemplates,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  Expression<bool> maintenanceEventsRefs(
    Expression<bool> Function($$MaintenanceEventsTableFilterComposer f) f,
  ) {
    final $$MaintenanceEventsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.maintenanceEvents,
      getReferencedColumn: (t) => t.scheduleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceEventsTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceEvents,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> maintenanceAdjustmentsRefs(
    Expression<bool> Function($$MaintenanceAdjustmentsTableFilterComposer f) f,
  ) {
    final $$MaintenanceAdjustmentsTableFilterComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceAdjustments,
          getReferencedColumn: (t) => t.scheduleId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceAdjustmentsTableFilterComposer(
                $db: $db,
                $table: $db.maintenanceAdjustments,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<bool> maintenanceSnoozesRefs(
    Expression<bool> Function($$MaintenanceSnoozesTableFilterComposer f) f,
  ) {
    final $$MaintenanceSnoozesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.maintenanceSnoozes,
      getReferencedColumn: (t) => t.scheduleId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceSnoozesTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceSnoozes,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$MaintenanceSchedulesTableOrderingComposer
    extends Composer<_$AppDatabase, $MaintenanceSchedulesTable> {
  $$MaintenanceSchedulesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get name => $composableBuilder(
    column: $table.name,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get intervalKm => $composableBuilder(
    column: $table.intervalKm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get intervalValue => $composableBuilder(
    column: $table.intervalValue,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get intervalUnit => $composableBuilder(
    column: $table.intervalUnit,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get initialDate => $composableBuilder(
    column: $table.initialDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get initialKm => $composableBuilder(
    column: $table.initialKm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get warningKm => $composableBuilder(
    column: $table.warningKm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get warningDays => $composableBuilder(
    column: $table.warningDays,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<bool> get enabled => $composableBuilder(
    column: $table.enabled,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  $$VehiclesTableOrderingComposer get vehicleId {
    final $$VehiclesTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableOrderingComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$MaintenanceTemplatesTableOrderingComposer get templateId {
    final $$MaintenanceTemplatesTableOrderingComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.templateId,
          referencedTable: $db.maintenanceTemplates,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceTemplatesTableOrderingComposer(
                $db: $db,
                $table: $db.maintenanceTemplates,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }
}

class $$MaintenanceSchedulesTableAnnotationComposer
    extends Composer<_$AppDatabase, $MaintenanceSchedulesTable> {
  $$MaintenanceSchedulesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get name =>
      $composableBuilder(column: $table.name, builder: (column) => column);

  GeneratedColumn<int> get intervalKm => $composableBuilder(
    column: $table.intervalKm,
    builder: (column) => column,
  );

  GeneratedColumn<int> get intervalValue => $composableBuilder(
    column: $table.intervalValue,
    builder: (column) => column,
  );

  GeneratedColumn<String> get intervalUnit => $composableBuilder(
    column: $table.intervalUnit,
    builder: (column) => column,
  );

  GeneratedColumn<String> get initialDate => $composableBuilder(
    column: $table.initialDate,
    builder: (column) => column,
  );

  GeneratedColumn<int> get initialKm =>
      $composableBuilder(column: $table.initialKm, builder: (column) => column);

  GeneratedColumn<int> get warningKm =>
      $composableBuilder(column: $table.warningKm, builder: (column) => column);

  GeneratedColumn<int> get warningDays => $composableBuilder(
    column: $table.warningDays,
    builder: (column) => column,
  );

  GeneratedColumn<bool> get enabled =>
      $composableBuilder(column: $table.enabled, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  $$VehiclesTableAnnotationComposer get vehicleId {
    final $$VehiclesTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableAnnotationComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$MaintenanceTemplatesTableAnnotationComposer get templateId {
    final $$MaintenanceTemplatesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.templateId,
          referencedTable: $db.maintenanceTemplates,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceTemplatesTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceTemplates,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }

  Expression<T> maintenanceEventsRefs<T extends Object>(
    Expression<T> Function($$MaintenanceEventsTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceEventsTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceEvents,
          getReferencedColumn: (t) => t.scheduleId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceEventsTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceEvents,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<T> maintenanceAdjustmentsRefs<T extends Object>(
    Expression<T> Function($$MaintenanceAdjustmentsTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceAdjustmentsTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceAdjustments,
          getReferencedColumn: (t) => t.scheduleId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceAdjustmentsTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceAdjustments,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<T> maintenanceSnoozesRefs<T extends Object>(
    Expression<T> Function($$MaintenanceSnoozesTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceSnoozesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceSnoozes,
          getReferencedColumn: (t) => t.scheduleId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSnoozesTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceSnoozes,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }
}

class $$MaintenanceSchedulesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $MaintenanceSchedulesTable,
          MaintenanceSchedule,
          $$MaintenanceSchedulesTableFilterComposer,
          $$MaintenanceSchedulesTableOrderingComposer,
          $$MaintenanceSchedulesTableAnnotationComposer,
          $$MaintenanceSchedulesTableCreateCompanionBuilder,
          $$MaintenanceSchedulesTableUpdateCompanionBuilder,
          (MaintenanceSchedule, $$MaintenanceSchedulesTableReferences),
          MaintenanceSchedule,
          PrefetchHooks Function({
            bool vehicleId,
            bool templateId,
            bool maintenanceEventsRefs,
            bool maintenanceAdjustmentsRefs,
            bool maintenanceSnoozesRefs,
          })
        > {
  $$MaintenanceSchedulesTableTableManager(
    _$AppDatabase db,
    $MaintenanceSchedulesTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$MaintenanceSchedulesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$MaintenanceSchedulesTableOrderingComposer(
                $db: db,
                $table: table,
              ),
          createComputedFieldComposer: () =>
              $$MaintenanceSchedulesTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> vehicleId = const Value.absent(),
                Value<String> name = const Value.absent(),
                Value<int?> intervalKm = const Value.absent(),
                Value<int?> intervalValue = const Value.absent(),
                Value<String?> intervalUnit = const Value.absent(),
                Value<String?> initialDate = const Value.absent(),
                Value<int?> initialKm = const Value.absent(),
                Value<int> warningKm = const Value.absent(),
                Value<int> warningDays = const Value.absent(),
                Value<bool> enabled = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<String?> templateId = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceSchedulesCompanion(
                id: id,
                vehicleId: vehicleId,
                name: name,
                intervalKm: intervalKm,
                intervalValue: intervalValue,
                intervalUnit: intervalUnit,
                initialDate: initialDate,
                initialKm: initialKm,
                warningKm: warningKm,
                warningDays: warningDays,
                enabled: enabled,
                createdAt: createdAt,
                updatedAt: updatedAt,
                templateId: templateId,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String vehicleId,
                required String name,
                Value<int?> intervalKm = const Value.absent(),
                Value<int?> intervalValue = const Value.absent(),
                Value<String?> intervalUnit = const Value.absent(),
                Value<String?> initialDate = const Value.absent(),
                Value<int?> initialKm = const Value.absent(),
                Value<int> warningKm = const Value.absent(),
                Value<int> warningDays = const Value.absent(),
                Value<bool> enabled = const Value.absent(),
                required DateTime createdAt,
                required DateTime updatedAt,
                Value<String?> templateId = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceSchedulesCompanion.insert(
                id: id,
                vehicleId: vehicleId,
                name: name,
                intervalKm: intervalKm,
                intervalValue: intervalValue,
                intervalUnit: intervalUnit,
                initialDate: initialDate,
                initialKm: initialKm,
                warningKm: warningKm,
                warningDays: warningDays,
                enabled: enabled,
                createdAt: createdAt,
                updatedAt: updatedAt,
                templateId: templateId,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$MaintenanceSchedulesTable, MaintenanceSchedule>(
                    table,
                  ),
                  $$MaintenanceSchedulesTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({
                vehicleId = false,
                templateId = false,
                maintenanceEventsRefs = false,
                maintenanceAdjustmentsRefs = false,
                maintenanceSnoozesRefs = false,
              }) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [
                    if (maintenanceEventsRefs) db.maintenanceEvents,
                    if (maintenanceAdjustmentsRefs) db.maintenanceAdjustments,
                    if (maintenanceSnoozesRefs) db.maintenanceSnoozes,
                  ],
                  addJoins:
                      <
                        T extends TableManagerState<
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic
                        >
                      >(state) {
                        if (vehicleId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.vehicleId,
                            referencedTable:
                                $$MaintenanceSchedulesTableReferences
                                    ._vehicleIdTable(db),
                            referencedColumn:
                                $$MaintenanceSchedulesTableReferences
                                    ._vehicleIdTable(db)
                                    .id,
                          ) as T;
                        }
                        if (templateId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.templateId,
                            referencedTable:
                                $$MaintenanceSchedulesTableReferences
                                    ._templateIdTable(db),
                            referencedColumn:
                                $$MaintenanceSchedulesTableReferences
                                    ._templateIdTable(db)
                                    .id,
                          ) as T;
                        }

                        return state;
                      },
                  getPrefetchedDataCallback: (items) async {
                    return [
                      if (maintenanceEventsRefs)
                        await $_getPrefetchedDataByColumns<
                          MaintenanceSchedule,
                          $MaintenanceSchedulesTable,
                          MaintenanceEvent,
                          $MaintenanceEventsTable
                        >(
                          currentTable: table,
                          referencedTable: $$MaintenanceSchedulesTableReferences
                              ._maintenanceEventsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$MaintenanceSchedulesTableReferences(
                                db,
                                table,
                                p0,
                              ).maintenanceEventsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'schedule_id',
                          typedResults: items,
                        ),
                      if (maintenanceAdjustmentsRefs)
                        await $_getPrefetchedDataByColumns<
                          MaintenanceSchedule,
                          $MaintenanceSchedulesTable,
                          MaintenanceAdjustment,
                          $MaintenanceAdjustmentsTable
                        >(
                          currentTable: table,
                          referencedTable: $$MaintenanceSchedulesTableReferences
                              ._maintenanceAdjustmentsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$MaintenanceSchedulesTableReferences(
                                db,
                                table,
                                p0,
                              ).maintenanceAdjustmentsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'schedule_id',
                          typedResults: items,
                        ),
                      if (maintenanceSnoozesRefs)
                        await $_getPrefetchedDataByColumns<
                          MaintenanceSchedule,
                          $MaintenanceSchedulesTable,
                          MaintenanceSnooze,
                          $MaintenanceSnoozesTable
                        >(
                          currentTable: table,
                          referencedTable: $$MaintenanceSchedulesTableReferences
                              ._maintenanceSnoozesRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$MaintenanceSchedulesTableReferences(
                                db,
                                table,
                                p0,
                              ).maintenanceSnoozesRefs,
                          currentColumn: 'id',
                          referencedColumn: 'schedule_id',
                          typedResults: items,
                        ),
                    ];
                  },
                );
              },
        ),
      );
}

typedef $$MaintenanceSchedulesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $MaintenanceSchedulesTable,
      MaintenanceSchedule,
      $$MaintenanceSchedulesTableFilterComposer,
      $$MaintenanceSchedulesTableOrderingComposer,
      $$MaintenanceSchedulesTableAnnotationComposer,
      $$MaintenanceSchedulesTableCreateCompanionBuilder,
      $$MaintenanceSchedulesTableUpdateCompanionBuilder,
      (MaintenanceSchedule, $$MaintenanceSchedulesTableReferences),
      MaintenanceSchedule,
      PrefetchHooks Function({
        bool vehicleId,
        bool templateId,
        bool maintenanceEventsRefs,
        bool maintenanceAdjustmentsRefs,
        bool maintenanceSnoozesRefs,
      })
    >;
typedef $$ServiceRecordsTableCreateCompanionBuilder =
    ServiceRecordsCompanion Function({
      required String id,
      required String vehicleId,
      required String serviceDate,
      Value<String?> odometerReadingId,
      Value<String?> workshopName,
      Value<String?> complaint,
      Value<String?> notes,
      required DateTime createdAt,
      required DateTime updatedAt,
      Value<int> rowid,
    });
typedef $$ServiceRecordsTableUpdateCompanionBuilder =
    ServiceRecordsCompanion Function({
      Value<String> id,
      Value<String> vehicleId,
      Value<String> serviceDate,
      Value<String?> odometerReadingId,
      Value<String?> workshopName,
      Value<String?> complaint,
      Value<String?> notes,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<int> rowid,
    });

final class $$ServiceRecordsTableReferences
    extends BaseReferences<_$AppDatabase, $ServiceRecordsTable, ServiceRecord> {
  $$ServiceRecordsTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static $VehiclesTable _vehicleIdTable(_$AppDatabase db) =>
      db.vehicles.createAlias('service_records__vehicle_id__vehicles__id');

  $$VehiclesTableProcessedTableManager get vehicleId {
    final $_column = $_itemColumn<String>('vehicle_id')!;

    final manager = $$VehiclesTableTableManager(
      $_db,
      $_db.vehicles,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_vehicleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $OdometerReadingsTable _odometerReadingIdTable(_$AppDatabase db) =>
      db.odometerReadings.createAlias(
        'service_records__odometer_reading_id__odometer_readings__id',
      );

  $$OdometerReadingsTableProcessedTableManager? get odometerReadingId {
    final $_column = $_itemColumn<String>('odometer_reading_id');
    if ($_column == null) return null;
    final manager = $$OdometerReadingsTableTableManager(
      $_db,
      $_db.odometerReadings,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_odometerReadingIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static MultiTypedResultKey<$MaintenanceEventsTable, List<MaintenanceEvent>>
  _maintenanceEventsRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.maintenanceEvents,
        aliasName: 'service_records__id__maintenance_events__service_record_id',
      );

  $$MaintenanceEventsTableProcessedTableManager get maintenanceEventsRefs {
    final manager =
        $$MaintenanceEventsTableTableManager(
          $_db,
          $_db.maintenanceEvents,
        ).filter(
          (f) => f.serviceRecordId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(
      _maintenanceEventsRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$ServiceItemsTable, List<ServiceItem>>
  _serviceItemsRefsTable(_$AppDatabase db) => MultiTypedResultKey.fromTable(
    db.serviceItems,
    aliasName: 'service_records__id__service_items__service_record_id',
  );

  $$ServiceItemsTableProcessedTableManager get serviceItemsRefs {
    final manager = $$ServiceItemsTableTableManager($_db, $_db.serviceItems)
        .filter(
          (f) => f.serviceRecordId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(_serviceItemsRefsTable($_db));
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$ServiceAttachmentsTable, List<ServiceAttachment>>
  _serviceAttachmentsRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.serviceAttachments,
        aliasName:
            'service_records__id__service_attachments__service_record_id',
      );

  $$ServiceAttachmentsTableProcessedTableManager get serviceAttachmentsRefs {
    final manager =
        $$ServiceAttachmentsTableTableManager(
          $_db,
          $_db.serviceAttachments,
        ).filter(
          (f) => f.serviceRecordId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(
      _serviceAttachmentsRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$RepairIssuesTable, List<RepairIssue>>
  _repairIssuesRefsTable(_$AppDatabase db) => MultiTypedResultKey.fromTable(
    db.repairIssues,
    aliasName: 'service_records__id__repair_issues__service_record_id',
  );

  $$RepairIssuesTableProcessedTableManager get repairIssuesRefs {
    final manager = $$RepairIssuesTableTableManager($_db, $_db.repairIssues)
        .filter(
          (f) => f.serviceRecordId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(_repairIssuesRefsTable($_db));
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }
}

class $$ServiceRecordsTableFilterComposer
    extends Composer<_$AppDatabase, $ServiceRecordsTable> {
  $$ServiceRecordsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get serviceDate => $composableBuilder(
    column: $table.serviceDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get workshopName => $composableBuilder(
    column: $table.workshopName,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get complaint => $composableBuilder(
    column: $table.complaint,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  $$VehiclesTableFilterComposer get vehicleId {
    final $$VehiclesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableFilterComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$OdometerReadingsTableFilterComposer get odometerReadingId {
    final $$OdometerReadingsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.odometerReadingId,
      referencedTable: $db.odometerReadings,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$OdometerReadingsTableFilterComposer(
            $db: $db,
            $table: $db.odometerReadings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  Expression<bool> maintenanceEventsRefs(
    Expression<bool> Function($$MaintenanceEventsTableFilterComposer f) f,
  ) {
    final $$MaintenanceEventsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.maintenanceEvents,
      getReferencedColumn: (t) => t.serviceRecordId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceEventsTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceEvents,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> serviceItemsRefs(
    Expression<bool> Function($$ServiceItemsTableFilterComposer f) f,
  ) {
    final $$ServiceItemsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceItems,
      getReferencedColumn: (t) => t.serviceRecordId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceItemsTableFilterComposer(
            $db: $db,
            $table: $db.serviceItems,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> serviceAttachmentsRefs(
    Expression<bool> Function($$ServiceAttachmentsTableFilterComposer f) f,
  ) {
    final $$ServiceAttachmentsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceAttachments,
      getReferencedColumn: (t) => t.serviceRecordId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceAttachmentsTableFilterComposer(
            $db: $db,
            $table: $db.serviceAttachments,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> repairIssuesRefs(
    Expression<bool> Function($$RepairIssuesTableFilterComposer f) f,
  ) {
    final $$RepairIssuesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.repairIssues,
      getReferencedColumn: (t) => t.serviceRecordId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$RepairIssuesTableFilterComposer(
            $db: $db,
            $table: $db.repairIssues,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$ServiceRecordsTableOrderingComposer
    extends Composer<_$AppDatabase, $ServiceRecordsTable> {
  $$ServiceRecordsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get serviceDate => $composableBuilder(
    column: $table.serviceDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get workshopName => $composableBuilder(
    column: $table.workshopName,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get complaint => $composableBuilder(
    column: $table.complaint,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  $$VehiclesTableOrderingComposer get vehicleId {
    final $$VehiclesTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableOrderingComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$OdometerReadingsTableOrderingComposer get odometerReadingId {
    final $$OdometerReadingsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.odometerReadingId,
      referencedTable: $db.odometerReadings,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$OdometerReadingsTableOrderingComposer(
            $db: $db,
            $table: $db.odometerReadings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$ServiceRecordsTableAnnotationComposer
    extends Composer<_$AppDatabase, $ServiceRecordsTable> {
  $$ServiceRecordsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get serviceDate => $composableBuilder(
    column: $table.serviceDate,
    builder: (column) => column,
  );

  GeneratedColumn<String> get workshopName => $composableBuilder(
    column: $table.workshopName,
    builder: (column) => column,
  );

  GeneratedColumn<String> get complaint =>
      $composableBuilder(column: $table.complaint, builder: (column) => column);

  GeneratedColumn<String> get notes =>
      $composableBuilder(column: $table.notes, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  $$VehiclesTableAnnotationComposer get vehicleId {
    final $$VehiclesTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableAnnotationComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$OdometerReadingsTableAnnotationComposer get odometerReadingId {
    final $$OdometerReadingsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.odometerReadingId,
      referencedTable: $db.odometerReadings,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$OdometerReadingsTableAnnotationComposer(
            $db: $db,
            $table: $db.odometerReadings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  Expression<T> maintenanceEventsRefs<T extends Object>(
    Expression<T> Function($$MaintenanceEventsTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceEventsTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceEvents,
          getReferencedColumn: (t) => t.serviceRecordId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceEventsTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceEvents,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<T> serviceItemsRefs<T extends Object>(
    Expression<T> Function($$ServiceItemsTableAnnotationComposer a) f,
  ) {
    final $$ServiceItemsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceItems,
      getReferencedColumn: (t) => t.serviceRecordId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceItemsTableAnnotationComposer(
            $db: $db,
            $table: $db.serviceItems,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<T> serviceAttachmentsRefs<T extends Object>(
    Expression<T> Function($$ServiceAttachmentsTableAnnotationComposer a) f,
  ) {
    final $$ServiceAttachmentsTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.serviceAttachments,
          getReferencedColumn: (t) => t.serviceRecordId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$ServiceAttachmentsTableAnnotationComposer(
                $db: $db,
                $table: $db.serviceAttachments,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<T> repairIssuesRefs<T extends Object>(
    Expression<T> Function($$RepairIssuesTableAnnotationComposer a) f,
  ) {
    final $$RepairIssuesTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.repairIssues,
      getReferencedColumn: (t) => t.serviceRecordId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$RepairIssuesTableAnnotationComposer(
            $db: $db,
            $table: $db.repairIssues,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$ServiceRecordsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $ServiceRecordsTable,
          ServiceRecord,
          $$ServiceRecordsTableFilterComposer,
          $$ServiceRecordsTableOrderingComposer,
          $$ServiceRecordsTableAnnotationComposer,
          $$ServiceRecordsTableCreateCompanionBuilder,
          $$ServiceRecordsTableUpdateCompanionBuilder,
          (ServiceRecord, $$ServiceRecordsTableReferences),
          ServiceRecord,
          PrefetchHooks Function({
            bool vehicleId,
            bool odometerReadingId,
            bool maintenanceEventsRefs,
            bool serviceItemsRefs,
            bool serviceAttachmentsRefs,
            bool repairIssuesRefs,
          })
        > {
  $$ServiceRecordsTableTableManager(
    _$AppDatabase db,
    $ServiceRecordsTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$ServiceRecordsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$ServiceRecordsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$ServiceRecordsTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> vehicleId = const Value.absent(),
                Value<String> serviceDate = const Value.absent(),
                Value<String?> odometerReadingId = const Value.absent(),
                Value<String?> workshopName = const Value.absent(),
                Value<String?> complaint = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => ServiceRecordsCompanion(
                id: id,
                vehicleId: vehicleId,
                serviceDate: serviceDate,
                odometerReadingId: odometerReadingId,
                workshopName: workshopName,
                complaint: complaint,
                notes: notes,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String vehicleId,
                required String serviceDate,
                Value<String?> odometerReadingId = const Value.absent(),
                Value<String?> workshopName = const Value.absent(),
                Value<String?> complaint = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                required DateTime createdAt,
                required DateTime updatedAt,
                Value<int> rowid = const Value.absent(),
              }) => ServiceRecordsCompanion.insert(
                id: id,
                vehicleId: vehicleId,
                serviceDate: serviceDate,
                odometerReadingId: odometerReadingId,
                workshopName: workshopName,
                complaint: complaint,
                notes: notes,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$ServiceRecordsTable, ServiceRecord>(table),
                  $$ServiceRecordsTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({
                vehicleId = false,
                odometerReadingId = false,
                maintenanceEventsRefs = false,
                serviceItemsRefs = false,
                serviceAttachmentsRefs = false,
                repairIssuesRefs = false,
              }) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [
                    if (maintenanceEventsRefs) db.maintenanceEvents,
                    if (serviceItemsRefs) db.serviceItems,
                    if (serviceAttachmentsRefs) db.serviceAttachments,
                    if (repairIssuesRefs) db.repairIssues,
                  ],
                  addJoins:
                      <
                        T extends TableManagerState<
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic
                        >
                      >(state) {
                        if (vehicleId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.vehicleId,
                            referencedTable: $$ServiceRecordsTableReferences
                                ._vehicleIdTable(db),
                            referencedColumn: $$ServiceRecordsTableReferences
                                ._vehicleIdTable(db)
                                .id,
                          ) as T;
                        }
                        if (odometerReadingId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.odometerReadingId,
                            referencedTable: $$ServiceRecordsTableReferences
                                ._odometerReadingIdTable(db),
                            referencedColumn: $$ServiceRecordsTableReferences
                                ._odometerReadingIdTable(db)
                                .id,
                          ) as T;
                        }

                        return state;
                      },
                  getPrefetchedDataCallback: (items) async {
                    return [
                      if (maintenanceEventsRefs)
                        await $_getPrefetchedDataByColumns<
                          ServiceRecord,
                          $ServiceRecordsTable,
                          MaintenanceEvent,
                          $MaintenanceEventsTable
                        >(
                          currentTable: table,
                          referencedTable: $$ServiceRecordsTableReferences
                              ._maintenanceEventsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$ServiceRecordsTableReferences(
                                db,
                                table,
                                p0,
                              ).maintenanceEventsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'service_record_id',
                          typedResults: items,
                        ),
                      if (serviceItemsRefs)
                        await $_getPrefetchedDataByColumns<
                          ServiceRecord,
                          $ServiceRecordsTable,
                          ServiceItem,
                          $ServiceItemsTable
                        >(
                          currentTable: table,
                          referencedTable: $$ServiceRecordsTableReferences
                              ._serviceItemsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$ServiceRecordsTableReferences(
                                db,
                                table,
                                p0,
                              ).serviceItemsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'service_record_id',
                          typedResults: items,
                        ),
                      if (serviceAttachmentsRefs)
                        await $_getPrefetchedDataByColumns<
                          ServiceRecord,
                          $ServiceRecordsTable,
                          ServiceAttachment,
                          $ServiceAttachmentsTable
                        >(
                          currentTable: table,
                          referencedTable: $$ServiceRecordsTableReferences
                              ._serviceAttachmentsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$ServiceRecordsTableReferences(
                                db,
                                table,
                                p0,
                              ).serviceAttachmentsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'service_record_id',
                          typedResults: items,
                        ),
                      if (repairIssuesRefs)
                        await $_getPrefetchedDataByColumns<
                          ServiceRecord,
                          $ServiceRecordsTable,
                          RepairIssue,
                          $RepairIssuesTable
                        >(
                          currentTable: table,
                          referencedTable: $$ServiceRecordsTableReferences
                              ._repairIssuesRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$ServiceRecordsTableReferences(
                                db,
                                table,
                                p0,
                              ).repairIssuesRefs,
                          currentColumn: 'id',
                          referencedColumn: 'service_record_id',
                          typedResults: items,
                        ),
                    ];
                  },
                );
              },
        ),
      );
}

typedef $$ServiceRecordsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $ServiceRecordsTable,
      ServiceRecord,
      $$ServiceRecordsTableFilterComposer,
      $$ServiceRecordsTableOrderingComposer,
      $$ServiceRecordsTableAnnotationComposer,
      $$ServiceRecordsTableCreateCompanionBuilder,
      $$ServiceRecordsTableUpdateCompanionBuilder,
      (ServiceRecord, $$ServiceRecordsTableReferences),
      ServiceRecord,
      PrefetchHooks Function({
        bool vehicleId,
        bool odometerReadingId,
        bool maintenanceEventsRefs,
        bool serviceItemsRefs,
        bool serviceAttachmentsRefs,
        bool repairIssuesRefs,
      })
    >;
typedef $$MaintenanceEventsTableCreateCompanionBuilder =
    MaintenanceEventsCompanion Function({
      required String id,
      required String scheduleId,
      Value<String?> serviceRecordId,
      required String completedDate,
      Value<String?> odometerReadingId,
      Value<String?> notes,
      required DateTime createdAt,
      required DateTime updatedAt,
      Value<int> rowid,
    });
typedef $$MaintenanceEventsTableUpdateCompanionBuilder =
    MaintenanceEventsCompanion Function({
      Value<String> id,
      Value<String> scheduleId,
      Value<String?> serviceRecordId,
      Value<String> completedDate,
      Value<String?> odometerReadingId,
      Value<String?> notes,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<int> rowid,
    });

final class $$MaintenanceEventsTableReferences
    extends
        BaseReferences<
          _$AppDatabase,
          $MaintenanceEventsTable,
          MaintenanceEvent
        > {
  $$MaintenanceEventsTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static $MaintenanceSchedulesTable _scheduleIdTable(_$AppDatabase db) =>
      db.maintenanceSchedules.createAlias(
        'maintenance_events__schedule_id__maintenance_schedules__id',
      );

  $$MaintenanceSchedulesTableProcessedTableManager get scheduleId {
    final $_column = $_itemColumn<String>('schedule_id')!;

    final manager = $$MaintenanceSchedulesTableTableManager(
      $_db,
      $_db.maintenanceSchedules,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_scheduleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $ServiceRecordsTable _serviceRecordIdTable(_$AppDatabase db) =>
      db.serviceRecords.createAlias(
        'maintenance_events__service_record_id__service_records__id',
      );

  $$ServiceRecordsTableProcessedTableManager? get serviceRecordId {
    final $_column = $_itemColumn<String>('service_record_id');
    if ($_column == null) return null;
    final manager = $$ServiceRecordsTableTableManager(
      $_db,
      $_db.serviceRecords,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_serviceRecordIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $OdometerReadingsTable _odometerReadingIdTable(_$AppDatabase db) =>
      db.odometerReadings.createAlias(
        'maintenance_events__odometer_reading_id__odometer_readings__id',
      );

  $$OdometerReadingsTableProcessedTableManager? get odometerReadingId {
    final $_column = $_itemColumn<String>('odometer_reading_id');
    if ($_column == null) return null;
    final manager = $$OdometerReadingsTableTableManager(
      $_db,
      $_db.odometerReadings,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_odometerReadingIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static MultiTypedResultKey<
    $MaintenanceAdjustmentsTable,
    List<MaintenanceAdjustment>
  >
  _maintenanceAdjustmentsRefsTable(
    _$AppDatabase db,
  ) => MultiTypedResultKey.fromTable(
    db.maintenanceAdjustments,
    aliasName:
        'maintenance_events__id__maintenance_adjustments__baseline_event_id',
  );

  $$MaintenanceAdjustmentsTableProcessedTableManager
  get maintenanceAdjustmentsRefs {
    final manager =
        $$MaintenanceAdjustmentsTableTableManager(
          $_db,
          $_db.maintenanceAdjustments,
        ).filter(
          (f) => f.baselineEventId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(
      _maintenanceAdjustmentsRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$MaintenanceSnoozesTable, List<MaintenanceSnooze>>
  _maintenanceSnoozesRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.maintenanceSnoozes,
        aliasName:
            'maintenance_events__id__maintenance_snoozes__baseline_event_id',
      );

  $$MaintenanceSnoozesTableProcessedTableManager get maintenanceSnoozesRefs {
    final manager =
        $$MaintenanceSnoozesTableTableManager(
          $_db,
          $_db.maintenanceSnoozes,
        ).filter(
          (f) => f.baselineEventId.id.sqlEquals($_itemColumn<String>('id')!),
        );

    final cache = $_typedResult.readTableOrNull(
      _maintenanceSnoozesRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }
}

class $$MaintenanceEventsTableFilterComposer
    extends Composer<_$AppDatabase, $MaintenanceEventsTable> {
  $$MaintenanceEventsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get completedDate => $composableBuilder(
    column: $table.completedDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  $$MaintenanceSchedulesTableFilterComposer get scheduleId {
    final $$MaintenanceSchedulesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.scheduleId,
      referencedTable: $db.maintenanceSchedules,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceSchedulesTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceSchedules,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$ServiceRecordsTableFilterComposer get serviceRecordId {
    final $$ServiceRecordsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableFilterComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$OdometerReadingsTableFilterComposer get odometerReadingId {
    final $$OdometerReadingsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.odometerReadingId,
      referencedTable: $db.odometerReadings,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$OdometerReadingsTableFilterComposer(
            $db: $db,
            $table: $db.odometerReadings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  Expression<bool> maintenanceAdjustmentsRefs(
    Expression<bool> Function($$MaintenanceAdjustmentsTableFilterComposer f) f,
  ) {
    final $$MaintenanceAdjustmentsTableFilterComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceAdjustments,
          getReferencedColumn: (t) => t.baselineEventId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceAdjustmentsTableFilterComposer(
                $db: $db,
                $table: $db.maintenanceAdjustments,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<bool> maintenanceSnoozesRefs(
    Expression<bool> Function($$MaintenanceSnoozesTableFilterComposer f) f,
  ) {
    final $$MaintenanceSnoozesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.maintenanceSnoozes,
      getReferencedColumn: (t) => t.baselineEventId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceSnoozesTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceSnoozes,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$MaintenanceEventsTableOrderingComposer
    extends Composer<_$AppDatabase, $MaintenanceEventsTable> {
  $$MaintenanceEventsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get completedDate => $composableBuilder(
    column: $table.completedDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  $$MaintenanceSchedulesTableOrderingComposer get scheduleId {
    final $$MaintenanceSchedulesTableOrderingComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.scheduleId,
          referencedTable: $db.maintenanceSchedules,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSchedulesTableOrderingComposer(
                $db: $db,
                $table: $db.maintenanceSchedules,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }

  $$ServiceRecordsTableOrderingComposer get serviceRecordId {
    final $$ServiceRecordsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableOrderingComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$OdometerReadingsTableOrderingComposer get odometerReadingId {
    final $$OdometerReadingsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.odometerReadingId,
      referencedTable: $db.odometerReadings,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$OdometerReadingsTableOrderingComposer(
            $db: $db,
            $table: $db.odometerReadings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$MaintenanceEventsTableAnnotationComposer
    extends Composer<_$AppDatabase, $MaintenanceEventsTable> {
  $$MaintenanceEventsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get completedDate => $composableBuilder(
    column: $table.completedDate,
    builder: (column) => column,
  );

  GeneratedColumn<String> get notes =>
      $composableBuilder(column: $table.notes, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  $$MaintenanceSchedulesTableAnnotationComposer get scheduleId {
    final $$MaintenanceSchedulesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.scheduleId,
          referencedTable: $db.maintenanceSchedules,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSchedulesTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceSchedules,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }

  $$ServiceRecordsTableAnnotationComposer get serviceRecordId {
    final $$ServiceRecordsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableAnnotationComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$OdometerReadingsTableAnnotationComposer get odometerReadingId {
    final $$OdometerReadingsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.odometerReadingId,
      referencedTable: $db.odometerReadings,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$OdometerReadingsTableAnnotationComposer(
            $db: $db,
            $table: $db.odometerReadings,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  Expression<T> maintenanceAdjustmentsRefs<T extends Object>(
    Expression<T> Function($$MaintenanceAdjustmentsTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceAdjustmentsTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceAdjustments,
          getReferencedColumn: (t) => t.baselineEventId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceAdjustmentsTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceAdjustments,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<T> maintenanceSnoozesRefs<T extends Object>(
    Expression<T> Function($$MaintenanceSnoozesTableAnnotationComposer a) f,
  ) {
    final $$MaintenanceSnoozesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.maintenanceSnoozes,
          getReferencedColumn: (t) => t.baselineEventId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSnoozesTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceSnoozes,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }
}

class $$MaintenanceEventsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $MaintenanceEventsTable,
          MaintenanceEvent,
          $$MaintenanceEventsTableFilterComposer,
          $$MaintenanceEventsTableOrderingComposer,
          $$MaintenanceEventsTableAnnotationComposer,
          $$MaintenanceEventsTableCreateCompanionBuilder,
          $$MaintenanceEventsTableUpdateCompanionBuilder,
          (MaintenanceEvent, $$MaintenanceEventsTableReferences),
          MaintenanceEvent,
          PrefetchHooks Function({
            bool scheduleId,
            bool serviceRecordId,
            bool odometerReadingId,
            bool maintenanceAdjustmentsRefs,
            bool maintenanceSnoozesRefs,
          })
        > {
  $$MaintenanceEventsTableTableManager(
    _$AppDatabase db,
    $MaintenanceEventsTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$MaintenanceEventsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$MaintenanceEventsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$MaintenanceEventsTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> scheduleId = const Value.absent(),
                Value<String?> serviceRecordId = const Value.absent(),
                Value<String> completedDate = const Value.absent(),
                Value<String?> odometerReadingId = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceEventsCompanion(
                id: id,
                scheduleId: scheduleId,
                serviceRecordId: serviceRecordId,
                completedDate: completedDate,
                odometerReadingId: odometerReadingId,
                notes: notes,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String scheduleId,
                Value<String?> serviceRecordId = const Value.absent(),
                required String completedDate,
                Value<String?> odometerReadingId = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                required DateTime createdAt,
                required DateTime updatedAt,
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceEventsCompanion.insert(
                id: id,
                scheduleId: scheduleId,
                serviceRecordId: serviceRecordId,
                completedDate: completedDate,
                odometerReadingId: odometerReadingId,
                notes: notes,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$MaintenanceEventsTable, MaintenanceEvent>(table),
                  $$MaintenanceEventsTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({
                scheduleId = false,
                serviceRecordId = false,
                odometerReadingId = false,
                maintenanceAdjustmentsRefs = false,
                maintenanceSnoozesRefs = false,
              }) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [
                    if (maintenanceAdjustmentsRefs) db.maintenanceAdjustments,
                    if (maintenanceSnoozesRefs) db.maintenanceSnoozes,
                  ],
                  addJoins:
                      <
                        T extends TableManagerState<
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic
                        >
                      >(state) {
                        if (scheduleId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.scheduleId,
                            referencedTable: $$MaintenanceEventsTableReferences
                                ._scheduleIdTable(db),
                            referencedColumn: $$MaintenanceEventsTableReferences
                                ._scheduleIdTable(db)
                                .id,
                          ) as T;
                        }
                        if (serviceRecordId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.serviceRecordId,
                            referencedTable: $$MaintenanceEventsTableReferences
                                ._serviceRecordIdTable(db),
                            referencedColumn: $$MaintenanceEventsTableReferences
                                ._serviceRecordIdTable(db)
                                .id,
                          ) as T;
                        }
                        if (odometerReadingId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.odometerReadingId,
                            referencedTable: $$MaintenanceEventsTableReferences
                                ._odometerReadingIdTable(db),
                            referencedColumn: $$MaintenanceEventsTableReferences
                                ._odometerReadingIdTable(db)
                                .id,
                          ) as T;
                        }

                        return state;
                      },
                  getPrefetchedDataCallback: (items) async {
                    return [
                      if (maintenanceAdjustmentsRefs)
                        await $_getPrefetchedDataByColumns<
                          MaintenanceEvent,
                          $MaintenanceEventsTable,
                          MaintenanceAdjustment,
                          $MaintenanceAdjustmentsTable
                        >(
                          currentTable: table,
                          referencedTable: $$MaintenanceEventsTableReferences
                              ._maintenanceAdjustmentsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$MaintenanceEventsTableReferences(
                                db,
                                table,
                                p0,
                              ).maintenanceAdjustmentsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'baseline_event_id',
                          typedResults: items,
                        ),
                      if (maintenanceSnoozesRefs)
                        await $_getPrefetchedDataByColumns<
                          MaintenanceEvent,
                          $MaintenanceEventsTable,
                          MaintenanceSnooze,
                          $MaintenanceSnoozesTable
                        >(
                          currentTable: table,
                          referencedTable: $$MaintenanceEventsTableReferences
                              ._maintenanceSnoozesRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$MaintenanceEventsTableReferences(
                                db,
                                table,
                                p0,
                              ).maintenanceSnoozesRefs,
                          currentColumn: 'id',
                          referencedColumn: 'baseline_event_id',
                          typedResults: items,
                        ),
                    ];
                  },
                );
              },
        ),
      );
}

typedef $$MaintenanceEventsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $MaintenanceEventsTable,
      MaintenanceEvent,
      $$MaintenanceEventsTableFilterComposer,
      $$MaintenanceEventsTableOrderingComposer,
      $$MaintenanceEventsTableAnnotationComposer,
      $$MaintenanceEventsTableCreateCompanionBuilder,
      $$MaintenanceEventsTableUpdateCompanionBuilder,
      (MaintenanceEvent, $$MaintenanceEventsTableReferences),
      MaintenanceEvent,
      PrefetchHooks Function({
        bool scheduleId,
        bool serviceRecordId,
        bool odometerReadingId,
        bool maintenanceAdjustmentsRefs,
        bool maintenanceSnoozesRefs,
      })
    >;
typedef $$MaintenanceAdjustmentsTableCreateCompanionBuilder =
    MaintenanceAdjustmentsCompanion Function({
      required String scheduleId,
      Value<String?> baselineEventId,
      Value<String?> originalDueDate,
      Value<int?> originalDueKm,
      Value<String?> adjustedDueDate,
      Value<int?> adjustedDueKm,
      Value<String?> reason,
      required DateTime createdAt,
      Value<int> rowid,
    });
typedef $$MaintenanceAdjustmentsTableUpdateCompanionBuilder =
    MaintenanceAdjustmentsCompanion Function({
      Value<String> scheduleId,
      Value<String?> baselineEventId,
      Value<String?> originalDueDate,
      Value<int?> originalDueKm,
      Value<String?> adjustedDueDate,
      Value<int?> adjustedDueKm,
      Value<String?> reason,
      Value<DateTime> createdAt,
      Value<int> rowid,
    });

final class $$MaintenanceAdjustmentsTableReferences
    extends
        BaseReferences<
          _$AppDatabase,
          $MaintenanceAdjustmentsTable,
          MaintenanceAdjustment
        > {
  $$MaintenanceAdjustmentsTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static $MaintenanceSchedulesTable _scheduleIdTable(_$AppDatabase db) =>
      db.maintenanceSchedules.createAlias(
        'maintenance_adjustments__schedule_id__maintenance_schedules__id',
      );

  $$MaintenanceSchedulesTableProcessedTableManager get scheduleId {
    final $_column = $_itemColumn<String>('schedule_id')!;

    final manager = $$MaintenanceSchedulesTableTableManager(
      $_db,
      $_db.maintenanceSchedules,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_scheduleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $MaintenanceEventsTable _baselineEventIdTable(_$AppDatabase db) =>
      db.maintenanceEvents.createAlias(
        'maintenance_adjustments__baseline_event_id__maintenance_events__id',
      );

  $$MaintenanceEventsTableProcessedTableManager? get baselineEventId {
    final $_column = $_itemColumn<String>('baseline_event_id');
    if ($_column == null) return null;
    final manager = $$MaintenanceEventsTableTableManager(
      $_db,
      $_db.maintenanceEvents,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_baselineEventIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }
}

class $$MaintenanceAdjustmentsTableFilterComposer
    extends Composer<_$AppDatabase, $MaintenanceAdjustmentsTable> {
  $$MaintenanceAdjustmentsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get originalDueDate => $composableBuilder(
    column: $table.originalDueDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get originalDueKm => $composableBuilder(
    column: $table.originalDueKm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get adjustedDueDate => $composableBuilder(
    column: $table.adjustedDueDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get adjustedDueKm => $composableBuilder(
    column: $table.adjustedDueKm,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get reason => $composableBuilder(
    column: $table.reason,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  $$MaintenanceSchedulesTableFilterComposer get scheduleId {
    final $$MaintenanceSchedulesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.scheduleId,
      referencedTable: $db.maintenanceSchedules,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceSchedulesTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceSchedules,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$MaintenanceEventsTableFilterComposer get baselineEventId {
    final $$MaintenanceEventsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.baselineEventId,
      referencedTable: $db.maintenanceEvents,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceEventsTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceEvents,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$MaintenanceAdjustmentsTableOrderingComposer
    extends Composer<_$AppDatabase, $MaintenanceAdjustmentsTable> {
  $$MaintenanceAdjustmentsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get originalDueDate => $composableBuilder(
    column: $table.originalDueDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get originalDueKm => $composableBuilder(
    column: $table.originalDueKm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get adjustedDueDate => $composableBuilder(
    column: $table.adjustedDueDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get adjustedDueKm => $composableBuilder(
    column: $table.adjustedDueKm,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get reason => $composableBuilder(
    column: $table.reason,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  $$MaintenanceSchedulesTableOrderingComposer get scheduleId {
    final $$MaintenanceSchedulesTableOrderingComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.scheduleId,
          referencedTable: $db.maintenanceSchedules,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSchedulesTableOrderingComposer(
                $db: $db,
                $table: $db.maintenanceSchedules,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }

  $$MaintenanceEventsTableOrderingComposer get baselineEventId {
    final $$MaintenanceEventsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.baselineEventId,
      referencedTable: $db.maintenanceEvents,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceEventsTableOrderingComposer(
            $db: $db,
            $table: $db.maintenanceEvents,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$MaintenanceAdjustmentsTableAnnotationComposer
    extends Composer<_$AppDatabase, $MaintenanceAdjustmentsTable> {
  $$MaintenanceAdjustmentsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get originalDueDate => $composableBuilder(
    column: $table.originalDueDate,
    builder: (column) => column,
  );

  GeneratedColumn<int> get originalDueKm => $composableBuilder(
    column: $table.originalDueKm,
    builder: (column) => column,
  );

  GeneratedColumn<String> get adjustedDueDate => $composableBuilder(
    column: $table.adjustedDueDate,
    builder: (column) => column,
  );

  GeneratedColumn<int> get adjustedDueKm => $composableBuilder(
    column: $table.adjustedDueKm,
    builder: (column) => column,
  );

  GeneratedColumn<String> get reason =>
      $composableBuilder(column: $table.reason, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  $$MaintenanceSchedulesTableAnnotationComposer get scheduleId {
    final $$MaintenanceSchedulesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.scheduleId,
          referencedTable: $db.maintenanceSchedules,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSchedulesTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceSchedules,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }

  $$MaintenanceEventsTableAnnotationComposer get baselineEventId {
    final $$MaintenanceEventsTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.baselineEventId,
          referencedTable: $db.maintenanceEvents,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceEventsTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceEvents,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }
}

class $$MaintenanceAdjustmentsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $MaintenanceAdjustmentsTable,
          MaintenanceAdjustment,
          $$MaintenanceAdjustmentsTableFilterComposer,
          $$MaintenanceAdjustmentsTableOrderingComposer,
          $$MaintenanceAdjustmentsTableAnnotationComposer,
          $$MaintenanceAdjustmentsTableCreateCompanionBuilder,
          $$MaintenanceAdjustmentsTableUpdateCompanionBuilder,
          (MaintenanceAdjustment, $$MaintenanceAdjustmentsTableReferences),
          MaintenanceAdjustment,
          PrefetchHooks Function({bool scheduleId, bool baselineEventId})
        > {
  $$MaintenanceAdjustmentsTableTableManager(
    _$AppDatabase db,
    $MaintenanceAdjustmentsTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$MaintenanceAdjustmentsTableFilterComposer(
                $db: db,
                $table: table,
              ),
          createOrderingComposer: () =>
              $$MaintenanceAdjustmentsTableOrderingComposer(
                $db: db,
                $table: table,
              ),
          createComputedFieldComposer: () =>
              $$MaintenanceAdjustmentsTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> scheduleId = const Value.absent(),
                Value<String?> baselineEventId = const Value.absent(),
                Value<String?> originalDueDate = const Value.absent(),
                Value<int?> originalDueKm = const Value.absent(),
                Value<String?> adjustedDueDate = const Value.absent(),
                Value<int?> adjustedDueKm = const Value.absent(),
                Value<String?> reason = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceAdjustmentsCompanion(
                scheduleId: scheduleId,
                baselineEventId: baselineEventId,
                originalDueDate: originalDueDate,
                originalDueKm: originalDueKm,
                adjustedDueDate: adjustedDueDate,
                adjustedDueKm: adjustedDueKm,
                reason: reason,
                createdAt: createdAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String scheduleId,
                Value<String?> baselineEventId = const Value.absent(),
                Value<String?> originalDueDate = const Value.absent(),
                Value<int?> originalDueKm = const Value.absent(),
                Value<String?> adjustedDueDate = const Value.absent(),
                Value<int?> adjustedDueKm = const Value.absent(),
                Value<String?> reason = const Value.absent(),
                required DateTime createdAt,
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceAdjustmentsCompanion.insert(
                scheduleId: scheduleId,
                baselineEventId: baselineEventId,
                originalDueDate: originalDueDate,
                originalDueKm: originalDueKm,
                adjustedDueDate: adjustedDueDate,
                adjustedDueKm: adjustedDueKm,
                reason: reason,
                createdAt: createdAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<
                    $MaintenanceAdjustmentsTable,
                    MaintenanceAdjustment
                  >(table),
                  $$MaintenanceAdjustmentsTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({scheduleId = false, baselineEventId = false}) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [],
                  addJoins:
                      <
                        T extends TableManagerState<
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic
                        >
                      >(state) {
                        if (scheduleId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.scheduleId,
                            referencedTable:
                                $$MaintenanceAdjustmentsTableReferences
                                    ._scheduleIdTable(db),
                            referencedColumn:
                                $$MaintenanceAdjustmentsTableReferences
                                    ._scheduleIdTable(db)
                                    .id,
                          ) as T;
                        }
                        if (baselineEventId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.baselineEventId,
                            referencedTable:
                                $$MaintenanceAdjustmentsTableReferences
                                    ._baselineEventIdTable(db),
                            referencedColumn:
                                $$MaintenanceAdjustmentsTableReferences
                                    ._baselineEventIdTable(db)
                                    .id,
                          ) as T;
                        }

                        return state;
                      },
                  getPrefetchedDataCallback: (items) async {
                    return [];
                  },
                );
              },
        ),
      );
}

typedef $$MaintenanceAdjustmentsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $MaintenanceAdjustmentsTable,
      MaintenanceAdjustment,
      $$MaintenanceAdjustmentsTableFilterComposer,
      $$MaintenanceAdjustmentsTableOrderingComposer,
      $$MaintenanceAdjustmentsTableAnnotationComposer,
      $$MaintenanceAdjustmentsTableCreateCompanionBuilder,
      $$MaintenanceAdjustmentsTableUpdateCompanionBuilder,
      (MaintenanceAdjustment, $$MaintenanceAdjustmentsTableReferences),
      MaintenanceAdjustment,
      PrefetchHooks Function({bool scheduleId, bool baselineEventId})
    >;
typedef $$MaintenanceSnoozesTableCreateCompanionBuilder =
    MaintenanceSnoozesCompanion Function({
      required String scheduleId,
      Value<String?> baselineEventId,
      required DateTime snoozedUntil,
      Value<int> rowid,
    });
typedef $$MaintenanceSnoozesTableUpdateCompanionBuilder =
    MaintenanceSnoozesCompanion Function({
      Value<String> scheduleId,
      Value<String?> baselineEventId,
      Value<DateTime> snoozedUntil,
      Value<int> rowid,
    });

final class $$MaintenanceSnoozesTableReferences
    extends
        BaseReferences<
          _$AppDatabase,
          $MaintenanceSnoozesTable,
          MaintenanceSnooze
        > {
  $$MaintenanceSnoozesTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static $MaintenanceSchedulesTable _scheduleIdTable(_$AppDatabase db) =>
      db.maintenanceSchedules.createAlias(
        'maintenance_snoozes__schedule_id__maintenance_schedules__id',
      );

  $$MaintenanceSchedulesTableProcessedTableManager get scheduleId {
    final $_column = $_itemColumn<String>('schedule_id')!;

    final manager = $$MaintenanceSchedulesTableTableManager(
      $_db,
      $_db.maintenanceSchedules,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_scheduleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $MaintenanceEventsTable _baselineEventIdTable(_$AppDatabase db) =>
      db.maintenanceEvents.createAlias(
        'maintenance_snoozes__baseline_event_id__maintenance_events__id',
      );

  $$MaintenanceEventsTableProcessedTableManager? get baselineEventId {
    final $_column = $_itemColumn<String>('baseline_event_id');
    if ($_column == null) return null;
    final manager = $$MaintenanceEventsTableTableManager(
      $_db,
      $_db.maintenanceEvents,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_baselineEventIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }
}

class $$MaintenanceSnoozesTableFilterComposer
    extends Composer<_$AppDatabase, $MaintenanceSnoozesTable> {
  $$MaintenanceSnoozesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<DateTime> get snoozedUntil => $composableBuilder(
    column: $table.snoozedUntil,
    builder: (column) => ColumnFilters(column),
  );

  $$MaintenanceSchedulesTableFilterComposer get scheduleId {
    final $$MaintenanceSchedulesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.scheduleId,
      referencedTable: $db.maintenanceSchedules,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceSchedulesTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceSchedules,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$MaintenanceEventsTableFilterComposer get baselineEventId {
    final $$MaintenanceEventsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.baselineEventId,
      referencedTable: $db.maintenanceEvents,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceEventsTableFilterComposer(
            $db: $db,
            $table: $db.maintenanceEvents,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$MaintenanceSnoozesTableOrderingComposer
    extends Composer<_$AppDatabase, $MaintenanceSnoozesTable> {
  $$MaintenanceSnoozesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<DateTime> get snoozedUntil => $composableBuilder(
    column: $table.snoozedUntil,
    builder: (column) => ColumnOrderings(column),
  );

  $$MaintenanceSchedulesTableOrderingComposer get scheduleId {
    final $$MaintenanceSchedulesTableOrderingComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.scheduleId,
          referencedTable: $db.maintenanceSchedules,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSchedulesTableOrderingComposer(
                $db: $db,
                $table: $db.maintenanceSchedules,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }

  $$MaintenanceEventsTableOrderingComposer get baselineEventId {
    final $$MaintenanceEventsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.baselineEventId,
      referencedTable: $db.maintenanceEvents,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$MaintenanceEventsTableOrderingComposer(
            $db: $db,
            $table: $db.maintenanceEvents,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$MaintenanceSnoozesTableAnnotationComposer
    extends Composer<_$AppDatabase, $MaintenanceSnoozesTable> {
  $$MaintenanceSnoozesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<DateTime> get snoozedUntil => $composableBuilder(
    column: $table.snoozedUntil,
    builder: (column) => column,
  );

  $$MaintenanceSchedulesTableAnnotationComposer get scheduleId {
    final $$MaintenanceSchedulesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.scheduleId,
          referencedTable: $db.maintenanceSchedules,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceSchedulesTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceSchedules,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }

  $$MaintenanceEventsTableAnnotationComposer get baselineEventId {
    final $$MaintenanceEventsTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.baselineEventId,
          referencedTable: $db.maintenanceEvents,
          getReferencedColumn: (t) => t.id,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$MaintenanceEventsTableAnnotationComposer(
                $db: $db,
                $table: $db.maintenanceEvents,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return composer;
  }
}

class $$MaintenanceSnoozesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $MaintenanceSnoozesTable,
          MaintenanceSnooze,
          $$MaintenanceSnoozesTableFilterComposer,
          $$MaintenanceSnoozesTableOrderingComposer,
          $$MaintenanceSnoozesTableAnnotationComposer,
          $$MaintenanceSnoozesTableCreateCompanionBuilder,
          $$MaintenanceSnoozesTableUpdateCompanionBuilder,
          (MaintenanceSnooze, $$MaintenanceSnoozesTableReferences),
          MaintenanceSnooze,
          PrefetchHooks Function({bool scheduleId, bool baselineEventId})
        > {
  $$MaintenanceSnoozesTableTableManager(
    _$AppDatabase db,
    $MaintenanceSnoozesTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$MaintenanceSnoozesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$MaintenanceSnoozesTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$MaintenanceSnoozesTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> scheduleId = const Value.absent(),
                Value<String?> baselineEventId = const Value.absent(),
                Value<DateTime> snoozedUntil = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceSnoozesCompanion(
                scheduleId: scheduleId,
                baselineEventId: baselineEventId,
                snoozedUntil: snoozedUntil,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String scheduleId,
                Value<String?> baselineEventId = const Value.absent(),
                required DateTime snoozedUntil,
                Value<int> rowid = const Value.absent(),
              }) => MaintenanceSnoozesCompanion.insert(
                scheduleId: scheduleId,
                baselineEventId: baselineEventId,
                snoozedUntil: snoozedUntil,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$MaintenanceSnoozesTable, MaintenanceSnooze>(
                    table,
                  ),
                  $$MaintenanceSnoozesTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({scheduleId = false, baselineEventId = false}) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [],
                  addJoins:
                      <
                        T extends TableManagerState<
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic
                        >
                      >(state) {
                        if (scheduleId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.scheduleId,
                            referencedTable: $$MaintenanceSnoozesTableReferences
                                ._scheduleIdTable(db),
                            referencedColumn:
                                $$MaintenanceSnoozesTableReferences
                                    ._scheduleIdTable(db)
                                    .id,
                          ) as T;
                        }
                        if (baselineEventId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.baselineEventId,
                            referencedTable: $$MaintenanceSnoozesTableReferences
                                ._baselineEventIdTable(db),
                            referencedColumn:
                                $$MaintenanceSnoozesTableReferences
                                    ._baselineEventIdTable(db)
                                    .id,
                          ) as T;
                        }

                        return state;
                      },
                  getPrefetchedDataCallback: (items) async {
                    return [];
                  },
                );
              },
        ),
      );
}

typedef $$MaintenanceSnoozesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $MaintenanceSnoozesTable,
      MaintenanceSnooze,
      $$MaintenanceSnoozesTableFilterComposer,
      $$MaintenanceSnoozesTableOrderingComposer,
      $$MaintenanceSnoozesTableAnnotationComposer,
      $$MaintenanceSnoozesTableCreateCompanionBuilder,
      $$MaintenanceSnoozesTableUpdateCompanionBuilder,
      (MaintenanceSnooze, $$MaintenanceSnoozesTableReferences),
      MaintenanceSnooze,
      PrefetchHooks Function({bool scheduleId, bool baselineEventId})
    >;
typedef $$SparePartsTableCreateCompanionBuilder = SparePartsCompanion Function({
  required String id,
  required String name,
  Value<String?> brand,
  Value<String?> partNumber,
  Value<String?> alternatives,
  Value<int?> lastPrice,
  Value<String?> supplier,
  Value<String?> notes,
  required DateTime createdAt,
  required DateTime updatedAt,
  Value<int> rowid,
});
typedef $$SparePartsTableUpdateCompanionBuilder = SparePartsCompanion Function({
  Value<String> id,
  Value<String> name,
  Value<String?> brand,
  Value<String?> partNumber,
  Value<String?> alternatives,
  Value<int?> lastPrice,
  Value<String?> supplier,
  Value<String?> notes,
  Value<DateTime> createdAt,
  Value<DateTime> updatedAt,
  Value<int> rowid,
});

final class $$SparePartsTableReferences
    extends BaseReferences<_$AppDatabase, $SparePartsTable, SparePart> {
  $$SparePartsTableReferences(super.$_db, super.$_table, super.$_typedResult);

  static MultiTypedResultKey<$PartCompatibilitiesTable, List<PartCompatibility>>
  _partCompatibilitiesRefsTable(_$AppDatabase db) =>
      MultiTypedResultKey.fromTable(
        db.partCompatibilities,
        aliasName: 'spare_parts__id__part_compatibilities__spare_part_id',
      );

  $$PartCompatibilitiesTableProcessedTableManager get partCompatibilitiesRefs {
    final manager = $$PartCompatibilitiesTableTableManager(
      $_db,
      $_db.partCompatibilities,
    ).filter((f) => f.sparePartId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(
      _partCompatibilitiesRefsTable($_db),
    );
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }

  static MultiTypedResultKey<$ServiceItemsTable, List<ServiceItem>>
  _serviceItemsRefsTable(_$AppDatabase db) => MultiTypedResultKey.fromTable(
    db.serviceItems,
    aliasName: 'spare_parts__id__service_items__spare_part_id',
  );

  $$ServiceItemsTableProcessedTableManager get serviceItemsRefs {
    final manager = $$ServiceItemsTableTableManager(
      $_db,
      $_db.serviceItems,
    ).filter((f) => f.sparePartId.id.sqlEquals($_itemColumn<String>('id')!));

    final cache = $_typedResult.readTableOrNull(_serviceItemsRefsTable($_db));
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: cache),
    );
  }
}

class $$SparePartsTableFilterComposer
    extends Composer<_$AppDatabase, $SparePartsTable> {
  $$SparePartsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get name => $composableBuilder(
    column: $table.name,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get brand => $composableBuilder(
    column: $table.brand,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get partNumber => $composableBuilder(
    column: $table.partNumber,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get alternatives => $composableBuilder(
    column: $table.alternatives,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get lastPrice => $composableBuilder(
    column: $table.lastPrice,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get supplier => $composableBuilder(
    column: $table.supplier,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  Expression<bool> partCompatibilitiesRefs(
    Expression<bool> Function($$PartCompatibilitiesTableFilterComposer f) f,
  ) {
    final $$PartCompatibilitiesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.partCompatibilities,
      getReferencedColumn: (t) => t.sparePartId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$PartCompatibilitiesTableFilterComposer(
            $db: $db,
            $table: $db.partCompatibilities,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }

  Expression<bool> serviceItemsRefs(
    Expression<bool> Function($$ServiceItemsTableFilterComposer f) f,
  ) {
    final $$ServiceItemsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceItems,
      getReferencedColumn: (t) => t.sparePartId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceItemsTableFilterComposer(
            $db: $db,
            $table: $db.serviceItems,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$SparePartsTableOrderingComposer
    extends Composer<_$AppDatabase, $SparePartsTable> {
  $$SparePartsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get name => $composableBuilder(
    column: $table.name,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get brand => $composableBuilder(
    column: $table.brand,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get partNumber => $composableBuilder(
    column: $table.partNumber,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get alternatives => $composableBuilder(
    column: $table.alternatives,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get lastPrice => $composableBuilder(
    column: $table.lastPrice,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get supplier => $composableBuilder(
    column: $table.supplier,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );
}

class $$SparePartsTableAnnotationComposer
    extends Composer<_$AppDatabase, $SparePartsTable> {
  $$SparePartsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get name =>
      $composableBuilder(column: $table.name, builder: (column) => column);

  GeneratedColumn<String> get brand =>
      $composableBuilder(column: $table.brand, builder: (column) => column);

  GeneratedColumn<String> get partNumber => $composableBuilder(
    column: $table.partNumber,
    builder: (column) => column,
  );

  GeneratedColumn<String> get alternatives => $composableBuilder(
    column: $table.alternatives,
    builder: (column) => column,
  );

  GeneratedColumn<int> get lastPrice =>
      $composableBuilder(column: $table.lastPrice, builder: (column) => column);

  GeneratedColumn<String> get supplier =>
      $composableBuilder(column: $table.supplier, builder: (column) => column);

  GeneratedColumn<String> get notes =>
      $composableBuilder(column: $table.notes, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  Expression<T> partCompatibilitiesRefs<T extends Object>(
    Expression<T> Function($$PartCompatibilitiesTableAnnotationComposer a) f,
  ) {
    final $$PartCompatibilitiesTableAnnotationComposer composer =
        $composerBuilder(
          composer: this,
          getCurrentColumn: (t) => t.id,
          referencedTable: $db.partCompatibilities,
          getReferencedColumn: (t) => t.sparePartId,
          builder:
              (
                joinBuilder, {
                $addJoinBuilderToRootComposer,
                $removeJoinBuilderFromRootComposer,
              }) => $$PartCompatibilitiesTableAnnotationComposer(
                $db: $db,
                $table: $db.partCompatibilities,
                $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
                joinBuilder: joinBuilder,
                $removeJoinBuilderFromRootComposer:
                    $removeJoinBuilderFromRootComposer,
              ),
        );
    return f(composer);
  }

  Expression<T> serviceItemsRefs<T extends Object>(
    Expression<T> Function($$ServiceItemsTableAnnotationComposer a) f,
  ) {
    final $$ServiceItemsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.id,
      referencedTable: $db.serviceItems,
      getReferencedColumn: (t) => t.sparePartId,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceItemsTableAnnotationComposer(
            $db: $db,
            $table: $db.serviceItems,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return f(composer);
  }
}

class $$SparePartsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $SparePartsTable,
          SparePart,
          $$SparePartsTableFilterComposer,
          $$SparePartsTableOrderingComposer,
          $$SparePartsTableAnnotationComposer,
          $$SparePartsTableCreateCompanionBuilder,
          $$SparePartsTableUpdateCompanionBuilder,
          (SparePart, $$SparePartsTableReferences),
          SparePart,
          PrefetchHooks Function({
            bool partCompatibilitiesRefs,
            bool serviceItemsRefs,
          })
        > {
  $$SparePartsTableTableManager(_$AppDatabase db, $SparePartsTable table)
    : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$SparePartsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$SparePartsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$SparePartsTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> name = const Value.absent(),
                Value<String?> brand = const Value.absent(),
                Value<String?> partNumber = const Value.absent(),
                Value<String?> alternatives = const Value.absent(),
                Value<int?> lastPrice = const Value.absent(),
                Value<String?> supplier = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => SparePartsCompanion(
                id: id,
                name: name,
                brand: brand,
                partNumber: partNumber,
                alternatives: alternatives,
                lastPrice: lastPrice,
                supplier: supplier,
                notes: notes,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String name,
                Value<String?> brand = const Value.absent(),
                Value<String?> partNumber = const Value.absent(),
                Value<String?> alternatives = const Value.absent(),
                Value<int?> lastPrice = const Value.absent(),
                Value<String?> supplier = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                required DateTime createdAt,
                required DateTime updatedAt,
                Value<int> rowid = const Value.absent(),
              }) => SparePartsCompanion.insert(
                id: id,
                name: name,
                brand: brand,
                partNumber: partNumber,
                alternatives: alternatives,
                lastPrice: lastPrice,
                supplier: supplier,
                notes: notes,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$SparePartsTable, SparePart>(table),
                  $$SparePartsTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({partCompatibilitiesRefs = false, serviceItemsRefs = false}) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [
                    if (partCompatibilitiesRefs) db.partCompatibilities,
                    if (serviceItemsRefs) db.serviceItems,
                  ],
                  addJoins: null,
                  getPrefetchedDataCallback: (items) async {
                    return [
                      if (partCompatibilitiesRefs)
                        await $_getPrefetchedDataByColumns<
                          SparePart,
                          $SparePartsTable,
                          PartCompatibility,
                          $PartCompatibilitiesTable
                        >(
                          currentTable: table,
                          referencedTable: $$SparePartsTableReferences
                              ._partCompatibilitiesRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$SparePartsTableReferences(
                                db,
                                table,
                                p0,
                              ).partCompatibilitiesRefs,
                          currentColumn: 'id',
                          referencedColumn: 'spare_part_id',
                          typedResults: items,
                        ),
                      if (serviceItemsRefs)
                        await $_getPrefetchedDataByColumns<
                          SparePart,
                          $SparePartsTable,
                          ServiceItem,
                          $ServiceItemsTable
                        >(
                          currentTable: table,
                          referencedTable: $$SparePartsTableReferences
                              ._serviceItemsRefsTable(db),
                          managerFromTypedResult: (p0) =>
                              $$SparePartsTableReferences(
                                db,
                                table,
                                p0,
                              ).serviceItemsRefs,
                          currentColumn: 'id',
                          referencedColumn: 'spare_part_id',
                          typedResults: items,
                        ),
                    ];
                  },
                );
              },
        ),
      );
}

typedef $$SparePartsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $SparePartsTable,
      SparePart,
      $$SparePartsTableFilterComposer,
      $$SparePartsTableOrderingComposer,
      $$SparePartsTableAnnotationComposer,
      $$SparePartsTableCreateCompanionBuilder,
      $$SparePartsTableUpdateCompanionBuilder,
      (SparePart, $$SparePartsTableReferences),
      SparePart,
      PrefetchHooks Function({
        bool partCompatibilitiesRefs,
        bool serviceItemsRefs,
      })
    >;
typedef $$PartCompatibilitiesTableCreateCompanionBuilder =
    PartCompatibilitiesCompanion Function({
      required String sparePartId,
      required String vehicleId,
      Value<String?> notes,
      Value<int> rowid,
    });
typedef $$PartCompatibilitiesTableUpdateCompanionBuilder =
    PartCompatibilitiesCompanion Function({
      Value<String> sparePartId,
      Value<String> vehicleId,
      Value<String?> notes,
      Value<int> rowid,
    });

final class $$PartCompatibilitiesTableReferences
    extends
        BaseReferences<
          _$AppDatabase,
          $PartCompatibilitiesTable,
          PartCompatibility
        > {
  $$PartCompatibilitiesTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static $SparePartsTable _sparePartIdTable(_$AppDatabase db) => db.spareParts
      .createAlias('part_compatibilities__spare_part_id__spare_parts__id');

  $$SparePartsTableProcessedTableManager get sparePartId {
    final $_column = $_itemColumn<String>('spare_part_id')!;

    final manager = $$SparePartsTableTableManager(
      $_db,
      $_db.spareParts,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_sparePartIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $VehiclesTable _vehicleIdTable(_$AppDatabase db) =>
      db.vehicles.createAlias('part_compatibilities__vehicle_id__vehicles__id');

  $$VehiclesTableProcessedTableManager get vehicleId {
    final $_column = $_itemColumn<String>('vehicle_id')!;

    final manager = $$VehiclesTableTableManager(
      $_db,
      $_db.vehicles,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_vehicleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }
}

class $$PartCompatibilitiesTableFilterComposer
    extends Composer<_$AppDatabase, $PartCompatibilitiesTable> {
  $$PartCompatibilitiesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnFilters(column),
  );

  $$SparePartsTableFilterComposer get sparePartId {
    final $$SparePartsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.sparePartId,
      referencedTable: $db.spareParts,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$SparePartsTableFilterComposer(
            $db: $db,
            $table: $db.spareParts,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$VehiclesTableFilterComposer get vehicleId {
    final $$VehiclesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableFilterComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$PartCompatibilitiesTableOrderingComposer
    extends Composer<_$AppDatabase, $PartCompatibilitiesTable> {
  $$PartCompatibilitiesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnOrderings(column),
  );

  $$SparePartsTableOrderingComposer get sparePartId {
    final $$SparePartsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.sparePartId,
      referencedTable: $db.spareParts,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$SparePartsTableOrderingComposer(
            $db: $db,
            $table: $db.spareParts,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$VehiclesTableOrderingComposer get vehicleId {
    final $$VehiclesTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableOrderingComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$PartCompatibilitiesTableAnnotationComposer
    extends Composer<_$AppDatabase, $PartCompatibilitiesTable> {
  $$PartCompatibilitiesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get notes =>
      $composableBuilder(column: $table.notes, builder: (column) => column);

  $$SparePartsTableAnnotationComposer get sparePartId {
    final $$SparePartsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.sparePartId,
      referencedTable: $db.spareParts,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$SparePartsTableAnnotationComposer(
            $db: $db,
            $table: $db.spareParts,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$VehiclesTableAnnotationComposer get vehicleId {
    final $$VehiclesTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableAnnotationComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$PartCompatibilitiesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $PartCompatibilitiesTable,
          PartCompatibility,
          $$PartCompatibilitiesTableFilterComposer,
          $$PartCompatibilitiesTableOrderingComposer,
          $$PartCompatibilitiesTableAnnotationComposer,
          $$PartCompatibilitiesTableCreateCompanionBuilder,
          $$PartCompatibilitiesTableUpdateCompanionBuilder,
          (PartCompatibility, $$PartCompatibilitiesTableReferences),
          PartCompatibility,
          PrefetchHooks Function({bool sparePartId, bool vehicleId})
        > {
  $$PartCompatibilitiesTableTableManager(
    _$AppDatabase db,
    $PartCompatibilitiesTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$PartCompatibilitiesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$PartCompatibilitiesTableOrderingComposer(
                $db: db,
                $table: table,
              ),
          createComputedFieldComposer: () =>
              $$PartCompatibilitiesTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> sparePartId = const Value.absent(),
                Value<String> vehicleId = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => PartCompatibilitiesCompanion(
                sparePartId: sparePartId,
                vehicleId: vehicleId,
                notes: notes,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String sparePartId,
                required String vehicleId,
                Value<String?> notes = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => PartCompatibilitiesCompanion.insert(
                sparePartId: sparePartId,
                vehicleId: vehicleId,
                notes: notes,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$PartCompatibilitiesTable, PartCompatibility>(
                    table,
                  ),
                  $$PartCompatibilitiesTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: ({sparePartId = false, vehicleId = false}) {
            return PrefetchHooks(
              db: db,
              explicitlyWatchedTables: [],
              addJoins:
                  <
                    T extends TableManagerState<
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic
                    >
                  >(state) {
                    if (sparePartId) {
                      state = state.withJoin(
                        currentTable: table,
                        currentColumn: table.sparePartId,
                        referencedTable: $$PartCompatibilitiesTableReferences
                            ._sparePartIdTable(db),
                        referencedColumn: $$PartCompatibilitiesTableReferences
                            ._sparePartIdTable(db)
                            .id,
                      ) as T;
                    }
                    if (vehicleId) {
                      state = state.withJoin(
                        currentTable: table,
                        currentColumn: table.vehicleId,
                        referencedTable: $$PartCompatibilitiesTableReferences
                            ._vehicleIdTable(db),
                        referencedColumn: $$PartCompatibilitiesTableReferences
                            ._vehicleIdTable(db)
                            .id,
                      ) as T;
                    }

                    return state;
                  },
              getPrefetchedDataCallback: (items) async {
                return [];
              },
            );
          },
        ),
      );
}

typedef $$PartCompatibilitiesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $PartCompatibilitiesTable,
      PartCompatibility,
      $$PartCompatibilitiesTableFilterComposer,
      $$PartCompatibilitiesTableOrderingComposer,
      $$PartCompatibilitiesTableAnnotationComposer,
      $$PartCompatibilitiesTableCreateCompanionBuilder,
      $$PartCompatibilitiesTableUpdateCompanionBuilder,
      (PartCompatibility, $$PartCompatibilitiesTableReferences),
      PartCompatibility,
      PrefetchHooks Function({bool sparePartId, bool vehicleId})
    >;
typedef $$ServiceItemsTableCreateCompanionBuilder =
    ServiceItemsCompanion Function({
      required String id,
      required String serviceRecordId,
      required String name,
      required String category,
      Value<int> quantityMilli,
      required int unitPrice,
      Value<String?> brand,
      Value<String?> partNumber,
      Value<String?> supplier,
      Value<String?> sparePartId,
      Value<String?> notes,
      Value<int> rowid,
    });
typedef $$ServiceItemsTableUpdateCompanionBuilder =
    ServiceItemsCompanion Function({
      Value<String> id,
      Value<String> serviceRecordId,
      Value<String> name,
      Value<String> category,
      Value<int> quantityMilli,
      Value<int> unitPrice,
      Value<String?> brand,
      Value<String?> partNumber,
      Value<String?> supplier,
      Value<String?> sparePartId,
      Value<String?> notes,
      Value<int> rowid,
    });

final class $$ServiceItemsTableReferences
    extends BaseReferences<_$AppDatabase, $ServiceItemsTable, ServiceItem> {
  $$ServiceItemsTableReferences(super.$_db, super.$_table, super.$_typedResult);

  static $ServiceRecordsTable _serviceRecordIdTable(_$AppDatabase db) => db
      .serviceRecords
      .createAlias('service_items__service_record_id__service_records__id');

  $$ServiceRecordsTableProcessedTableManager get serviceRecordId {
    final $_column = $_itemColumn<String>('service_record_id')!;

    final manager = $$ServiceRecordsTableTableManager(
      $_db,
      $_db.serviceRecords,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_serviceRecordIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $SparePartsTable _sparePartIdTable(_$AppDatabase db) => db.spareParts
      .createAlias('service_items__spare_part_id__spare_parts__id');

  $$SparePartsTableProcessedTableManager? get sparePartId {
    final $_column = $_itemColumn<String>('spare_part_id');
    if ($_column == null) return null;
    final manager = $$SparePartsTableTableManager(
      $_db,
      $_db.spareParts,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_sparePartIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }
}

class $$ServiceItemsTableFilterComposer
    extends Composer<_$AppDatabase, $ServiceItemsTable> {
  $$ServiceItemsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get name => $composableBuilder(
    column: $table.name,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get category => $composableBuilder(
    column: $table.category,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get quantityMilli => $composableBuilder(
    column: $table.quantityMilli,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get unitPrice => $composableBuilder(
    column: $table.unitPrice,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get brand => $composableBuilder(
    column: $table.brand,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get partNumber => $composableBuilder(
    column: $table.partNumber,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get supplier => $composableBuilder(
    column: $table.supplier,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnFilters(column),
  );

  $$ServiceRecordsTableFilterComposer get serviceRecordId {
    final $$ServiceRecordsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableFilterComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$SparePartsTableFilterComposer get sparePartId {
    final $$SparePartsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.sparePartId,
      referencedTable: $db.spareParts,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$SparePartsTableFilterComposer(
            $db: $db,
            $table: $db.spareParts,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$ServiceItemsTableOrderingComposer
    extends Composer<_$AppDatabase, $ServiceItemsTable> {
  $$ServiceItemsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get name => $composableBuilder(
    column: $table.name,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get category => $composableBuilder(
    column: $table.category,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get quantityMilli => $composableBuilder(
    column: $table.quantityMilli,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get unitPrice => $composableBuilder(
    column: $table.unitPrice,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get brand => $composableBuilder(
    column: $table.brand,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get partNumber => $composableBuilder(
    column: $table.partNumber,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get supplier => $composableBuilder(
    column: $table.supplier,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get notes => $composableBuilder(
    column: $table.notes,
    builder: (column) => ColumnOrderings(column),
  );

  $$ServiceRecordsTableOrderingComposer get serviceRecordId {
    final $$ServiceRecordsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableOrderingComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$SparePartsTableOrderingComposer get sparePartId {
    final $$SparePartsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.sparePartId,
      referencedTable: $db.spareParts,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$SparePartsTableOrderingComposer(
            $db: $db,
            $table: $db.spareParts,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$ServiceItemsTableAnnotationComposer
    extends Composer<_$AppDatabase, $ServiceItemsTable> {
  $$ServiceItemsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get name =>
      $composableBuilder(column: $table.name, builder: (column) => column);

  GeneratedColumn<String> get category =>
      $composableBuilder(column: $table.category, builder: (column) => column);

  GeneratedColumn<int> get quantityMilli => $composableBuilder(
    column: $table.quantityMilli,
    builder: (column) => column,
  );

  GeneratedColumn<int> get unitPrice =>
      $composableBuilder(column: $table.unitPrice, builder: (column) => column);

  GeneratedColumn<String> get brand =>
      $composableBuilder(column: $table.brand, builder: (column) => column);

  GeneratedColumn<String> get partNumber => $composableBuilder(
    column: $table.partNumber,
    builder: (column) => column,
  );

  GeneratedColumn<String> get supplier =>
      $composableBuilder(column: $table.supplier, builder: (column) => column);

  GeneratedColumn<String> get notes =>
      $composableBuilder(column: $table.notes, builder: (column) => column);

  $$ServiceRecordsTableAnnotationComposer get serviceRecordId {
    final $$ServiceRecordsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableAnnotationComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$SparePartsTableAnnotationComposer get sparePartId {
    final $$SparePartsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.sparePartId,
      referencedTable: $db.spareParts,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$SparePartsTableAnnotationComposer(
            $db: $db,
            $table: $db.spareParts,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$ServiceItemsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $ServiceItemsTable,
          ServiceItem,
          $$ServiceItemsTableFilterComposer,
          $$ServiceItemsTableOrderingComposer,
          $$ServiceItemsTableAnnotationComposer,
          $$ServiceItemsTableCreateCompanionBuilder,
          $$ServiceItemsTableUpdateCompanionBuilder,
          (ServiceItem, $$ServiceItemsTableReferences),
          ServiceItem,
          PrefetchHooks Function({bool serviceRecordId, bool sparePartId})
        > {
  $$ServiceItemsTableTableManager(_$AppDatabase db, $ServiceItemsTable table)
    : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$ServiceItemsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$ServiceItemsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$ServiceItemsTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> serviceRecordId = const Value.absent(),
                Value<String> name = const Value.absent(),
                Value<String> category = const Value.absent(),
                Value<int> quantityMilli = const Value.absent(),
                Value<int> unitPrice = const Value.absent(),
                Value<String?> brand = const Value.absent(),
                Value<String?> partNumber = const Value.absent(),
                Value<String?> supplier = const Value.absent(),
                Value<String?> sparePartId = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => ServiceItemsCompanion(
                id: id,
                serviceRecordId: serviceRecordId,
                name: name,
                category: category,
                quantityMilli: quantityMilli,
                unitPrice: unitPrice,
                brand: brand,
                partNumber: partNumber,
                supplier: supplier,
                sparePartId: sparePartId,
                notes: notes,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String serviceRecordId,
                required String name,
                required String category,
                Value<int> quantityMilli = const Value.absent(),
                required int unitPrice,
                Value<String?> brand = const Value.absent(),
                Value<String?> partNumber = const Value.absent(),
                Value<String?> supplier = const Value.absent(),
                Value<String?> sparePartId = const Value.absent(),
                Value<String?> notes = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => ServiceItemsCompanion.insert(
                id: id,
                serviceRecordId: serviceRecordId,
                name: name,
                category: category,
                quantityMilli: quantityMilli,
                unitPrice: unitPrice,
                brand: brand,
                partNumber: partNumber,
                supplier: supplier,
                sparePartId: sparePartId,
                notes: notes,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$ServiceItemsTable, ServiceItem>(table),
                  $$ServiceItemsTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({serviceRecordId = false, sparePartId = false}) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [],
                  addJoins:
                      <
                        T extends TableManagerState<
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic
                        >
                      >(state) {
                        if (serviceRecordId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.serviceRecordId,
                            referencedTable: $$ServiceItemsTableReferences
                                ._serviceRecordIdTable(db),
                            referencedColumn: $$ServiceItemsTableReferences
                                ._serviceRecordIdTable(db)
                                .id,
                          ) as T;
                        }
                        if (sparePartId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.sparePartId,
                            referencedTable: $$ServiceItemsTableReferences
                                ._sparePartIdTable(db),
                            referencedColumn: $$ServiceItemsTableReferences
                                ._sparePartIdTable(db)
                                .id,
                          ) as T;
                        }

                        return state;
                      },
                  getPrefetchedDataCallback: (items) async {
                    return [];
                  },
                );
              },
        ),
      );
}

typedef $$ServiceItemsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $ServiceItemsTable,
      ServiceItem,
      $$ServiceItemsTableFilterComposer,
      $$ServiceItemsTableOrderingComposer,
      $$ServiceItemsTableAnnotationComposer,
      $$ServiceItemsTableCreateCompanionBuilder,
      $$ServiceItemsTableUpdateCompanionBuilder,
      (ServiceItem, $$ServiceItemsTableReferences),
      ServiceItem,
      PrefetchHooks Function({bool serviceRecordId, bool sparePartId})
    >;
typedef $$ServiceAttachmentsTableCreateCompanionBuilder =
    ServiceAttachmentsCompanion Function({
      required String id,
      required String serviceRecordId,
      required String relativePath,
      required DateTime createdAt,
      Value<int> rowid,
    });
typedef $$ServiceAttachmentsTableUpdateCompanionBuilder =
    ServiceAttachmentsCompanion Function({
      Value<String> id,
      Value<String> serviceRecordId,
      Value<String> relativePath,
      Value<DateTime> createdAt,
      Value<int> rowid,
    });

final class $$ServiceAttachmentsTableReferences
    extends
        BaseReferences<
          _$AppDatabase,
          $ServiceAttachmentsTable,
          ServiceAttachment
        > {
  $$ServiceAttachmentsTableReferences(
    super.$_db,
    super.$_table,
    super.$_typedResult,
  );

  static $ServiceRecordsTable _serviceRecordIdTable(_$AppDatabase db) =>
      db.serviceRecords.createAlias(
        'service_attachments__service_record_id__service_records__id',
      );

  $$ServiceRecordsTableProcessedTableManager get serviceRecordId {
    final $_column = $_itemColumn<String>('service_record_id')!;

    final manager = $$ServiceRecordsTableTableManager(
      $_db,
      $_db.serviceRecords,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_serviceRecordIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }
}

class $$ServiceAttachmentsTableFilterComposer
    extends Composer<_$AppDatabase, $ServiceAttachmentsTable> {
  $$ServiceAttachmentsTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get relativePath => $composableBuilder(
    column: $table.relativePath,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  $$ServiceRecordsTableFilterComposer get serviceRecordId {
    final $$ServiceRecordsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableFilterComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$ServiceAttachmentsTableOrderingComposer
    extends Composer<_$AppDatabase, $ServiceAttachmentsTable> {
  $$ServiceAttachmentsTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get relativePath => $composableBuilder(
    column: $table.relativePath,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  $$ServiceRecordsTableOrderingComposer get serviceRecordId {
    final $$ServiceRecordsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableOrderingComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$ServiceAttachmentsTableAnnotationComposer
    extends Composer<_$AppDatabase, $ServiceAttachmentsTable> {
  $$ServiceAttachmentsTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get relativePath => $composableBuilder(
    column: $table.relativePath,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  $$ServiceRecordsTableAnnotationComposer get serviceRecordId {
    final $$ServiceRecordsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableAnnotationComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$ServiceAttachmentsTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $ServiceAttachmentsTable,
          ServiceAttachment,
          $$ServiceAttachmentsTableFilterComposer,
          $$ServiceAttachmentsTableOrderingComposer,
          $$ServiceAttachmentsTableAnnotationComposer,
          $$ServiceAttachmentsTableCreateCompanionBuilder,
          $$ServiceAttachmentsTableUpdateCompanionBuilder,
          (ServiceAttachment, $$ServiceAttachmentsTableReferences),
          ServiceAttachment,
          PrefetchHooks Function({bool serviceRecordId})
        > {
  $$ServiceAttachmentsTableTableManager(
    _$AppDatabase db,
    $ServiceAttachmentsTable table,
  ) : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$ServiceAttachmentsTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$ServiceAttachmentsTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$ServiceAttachmentsTableAnnotationComposer(
                $db: db,
                $table: table,
              ),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> serviceRecordId = const Value.absent(),
                Value<String> relativePath = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => ServiceAttachmentsCompanion(
                id: id,
                serviceRecordId: serviceRecordId,
                relativePath: relativePath,
                createdAt: createdAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String serviceRecordId,
                required String relativePath,
                required DateTime createdAt,
                Value<int> rowid = const Value.absent(),
              }) => ServiceAttachmentsCompanion.insert(
                id: id,
                serviceRecordId: serviceRecordId,
                relativePath: relativePath,
                createdAt: createdAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$ServiceAttachmentsTable, ServiceAttachment>(
                    table,
                  ),
                  $$ServiceAttachmentsTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback: ({serviceRecordId = false}) {
            return PrefetchHooks(
              db: db,
              explicitlyWatchedTables: [],
              addJoins:
                  <
                    T extends TableManagerState<
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic,
                      dynamic
                    >
                  >(state) {
                    if (serviceRecordId) {
                      state = state.withJoin(
                        currentTable: table,
                        currentColumn: table.serviceRecordId,
                        referencedTable: $$ServiceAttachmentsTableReferences
                            ._serviceRecordIdTable(db),
                        referencedColumn: $$ServiceAttachmentsTableReferences
                            ._serviceRecordIdTable(db)
                            .id,
                      ) as T;
                    }

                    return state;
                  },
              getPrefetchedDataCallback: (items) async {
                return [];
              },
            );
          },
        ),
      );
}

typedef $$ServiceAttachmentsTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $ServiceAttachmentsTable,
      ServiceAttachment,
      $$ServiceAttachmentsTableFilterComposer,
      $$ServiceAttachmentsTableOrderingComposer,
      $$ServiceAttachmentsTableAnnotationComposer,
      $$ServiceAttachmentsTableCreateCompanionBuilder,
      $$ServiceAttachmentsTableUpdateCompanionBuilder,
      (ServiceAttachment, $$ServiceAttachmentsTableReferences),
      ServiceAttachment,
      PrefetchHooks Function({bool serviceRecordId})
    >;
typedef $$RepairIssuesTableCreateCompanionBuilder =
    RepairIssuesCompanion Function({
      required String id,
      required String vehicleId,
      required String title,
      Value<String?> description,
      required String identifiedDate,
      required String priority,
      Value<String> status,
      Value<int?> estimatedCost,
      Value<String?> targetDate,
      Value<String?> resolvedDate,
      Value<String?> serviceRecordId,
      required DateTime createdAt,
      required DateTime updatedAt,
      Value<int> rowid,
    });
typedef $$RepairIssuesTableUpdateCompanionBuilder =
    RepairIssuesCompanion Function({
      Value<String> id,
      Value<String> vehicleId,
      Value<String> title,
      Value<String?> description,
      Value<String> identifiedDate,
      Value<String> priority,
      Value<String> status,
      Value<int?> estimatedCost,
      Value<String?> targetDate,
      Value<String?> resolvedDate,
      Value<String?> serviceRecordId,
      Value<DateTime> createdAt,
      Value<DateTime> updatedAt,
      Value<int> rowid,
    });

final class $$RepairIssuesTableReferences
    extends BaseReferences<_$AppDatabase, $RepairIssuesTable, RepairIssue> {
  $$RepairIssuesTableReferences(super.$_db, super.$_table, super.$_typedResult);

  static $VehiclesTable _vehicleIdTable(_$AppDatabase db) =>
      db.vehicles.createAlias('repair_issues__vehicle_id__vehicles__id');

  $$VehiclesTableProcessedTableManager get vehicleId {
    final $_column = $_itemColumn<String>('vehicle_id')!;

    final manager = $$VehiclesTableTableManager(
      $_db,
      $_db.vehicles,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_vehicleIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }

  static $ServiceRecordsTable _serviceRecordIdTable(_$AppDatabase db) => db
      .serviceRecords
      .createAlias('repair_issues__service_record_id__service_records__id');

  $$ServiceRecordsTableProcessedTableManager? get serviceRecordId {
    final $_column = $_itemColumn<String>('service_record_id');
    if ($_column == null) return null;
    final manager = $$ServiceRecordsTableTableManager(
      $_db,
      $_db.serviceRecords,
    ).filter((f) => f.id.sqlEquals($_column));
    final item = $_typedResult.readTableOrNull(_serviceRecordIdTable($_db));
    if (item == null) return manager;
    return ProcessedTableManager(
      manager.$state.copyWith(prefetchedData: [item]),
    );
  }
}

class $$RepairIssuesTableFilterComposer
    extends Composer<_$AppDatabase, $RepairIssuesTable> {
  $$RepairIssuesTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get title => $composableBuilder(
    column: $table.title,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get description => $composableBuilder(
    column: $table.description,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get identifiedDate => $composableBuilder(
    column: $table.identifiedDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get priority => $composableBuilder(
    column: $table.priority,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get status => $composableBuilder(
    column: $table.status,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<int> get estimatedCost => $composableBuilder(
    column: $table.estimatedCost,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get targetDate => $composableBuilder(
    column: $table.targetDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<String> get resolvedDate => $composableBuilder(
    column: $table.resolvedDate,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnFilters(column),
  );

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnFilters(column),
  );

  $$VehiclesTableFilterComposer get vehicleId {
    final $$VehiclesTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableFilterComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$ServiceRecordsTableFilterComposer get serviceRecordId {
    final $$ServiceRecordsTableFilterComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableFilterComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$RepairIssuesTableOrderingComposer
    extends Composer<_$AppDatabase, $RepairIssuesTable> {
  $$RepairIssuesTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get id => $composableBuilder(
    column: $table.id,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get title => $composableBuilder(
    column: $table.title,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get description => $composableBuilder(
    column: $table.description,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get identifiedDate => $composableBuilder(
    column: $table.identifiedDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get priority => $composableBuilder(
    column: $table.priority,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get status => $composableBuilder(
    column: $table.status,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<int> get estimatedCost => $composableBuilder(
    column: $table.estimatedCost,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get targetDate => $composableBuilder(
    column: $table.targetDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<String> get resolvedDate => $composableBuilder(
    column: $table.resolvedDate,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
    column: $table.createdAt,
    builder: (column) => ColumnOrderings(column),
  );

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
    column: $table.updatedAt,
    builder: (column) => ColumnOrderings(column),
  );

  $$VehiclesTableOrderingComposer get vehicleId {
    final $$VehiclesTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableOrderingComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$ServiceRecordsTableOrderingComposer get serviceRecordId {
    final $$ServiceRecordsTableOrderingComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableOrderingComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$RepairIssuesTableAnnotationComposer
    extends Composer<_$AppDatabase, $RepairIssuesTable> {
  $$RepairIssuesTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get title =>
      $composableBuilder(column: $table.title, builder: (column) => column);

  GeneratedColumn<String> get description => $composableBuilder(
    column: $table.description,
    builder: (column) => column,
  );

  GeneratedColumn<String> get identifiedDate => $composableBuilder(
    column: $table.identifiedDate,
    builder: (column) => column,
  );

  GeneratedColumn<String> get priority =>
      $composableBuilder(column: $table.priority, builder: (column) => column);

  GeneratedColumn<String> get status =>
      $composableBuilder(column: $table.status, builder: (column) => column);

  GeneratedColumn<int> get estimatedCost => $composableBuilder(
    column: $table.estimatedCost,
    builder: (column) => column,
  );

  GeneratedColumn<String> get targetDate => $composableBuilder(
    column: $table.targetDate,
    builder: (column) => column,
  );

  GeneratedColumn<String> get resolvedDate => $composableBuilder(
    column: $table.resolvedDate,
    builder: (column) => column,
  );

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);

  $$VehiclesTableAnnotationComposer get vehicleId {
    final $$VehiclesTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.vehicleId,
      referencedTable: $db.vehicles,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$VehiclesTableAnnotationComposer(
            $db: $db,
            $table: $db.vehicles,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }

  $$ServiceRecordsTableAnnotationComposer get serviceRecordId {
    final $$ServiceRecordsTableAnnotationComposer composer = $composerBuilder(
      composer: this,
      getCurrentColumn: (t) => t.serviceRecordId,
      referencedTable: $db.serviceRecords,
      getReferencedColumn: (t) => t.id,
      builder:
          (
            joinBuilder, {
            $addJoinBuilderToRootComposer,
            $removeJoinBuilderFromRootComposer,
          }) => $$ServiceRecordsTableAnnotationComposer(
            $db: $db,
            $table: $db.serviceRecords,
            $addJoinBuilderToRootComposer: $addJoinBuilderToRootComposer,
            joinBuilder: joinBuilder,
            $removeJoinBuilderFromRootComposer:
                $removeJoinBuilderFromRootComposer,
          ),
    );
    return composer;
  }
}

class $$RepairIssuesTableTableManager
    extends
        RootTableManager<
          _$AppDatabase,
          $RepairIssuesTable,
          RepairIssue,
          $$RepairIssuesTableFilterComposer,
          $$RepairIssuesTableOrderingComposer,
          $$RepairIssuesTableAnnotationComposer,
          $$RepairIssuesTableCreateCompanionBuilder,
          $$RepairIssuesTableUpdateCompanionBuilder,
          (RepairIssue, $$RepairIssuesTableReferences),
          RepairIssue,
          PrefetchHooks Function({bool vehicleId, bool serviceRecordId})
        > {
  $$RepairIssuesTableTableManager(_$AppDatabase db, $RepairIssuesTable table)
    : super(
        TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$RepairIssuesTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$RepairIssuesTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$RepairIssuesTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback:
              ({
                Value<String> id = const Value.absent(),
                Value<String> vehicleId = const Value.absent(),
                Value<String> title = const Value.absent(),
                Value<String?> description = const Value.absent(),
                Value<String> identifiedDate = const Value.absent(),
                Value<String> priority = const Value.absent(),
                Value<String> status = const Value.absent(),
                Value<int?> estimatedCost = const Value.absent(),
                Value<String?> targetDate = const Value.absent(),
                Value<String?> resolvedDate = const Value.absent(),
                Value<String?> serviceRecordId = const Value.absent(),
                Value<DateTime> createdAt = const Value.absent(),
                Value<DateTime> updatedAt = const Value.absent(),
                Value<int> rowid = const Value.absent(),
              }) => RepairIssuesCompanion(
                id: id,
                vehicleId: vehicleId,
                title: title,
                description: description,
                identifiedDate: identifiedDate,
                priority: priority,
                status: status,
                estimatedCost: estimatedCost,
                targetDate: targetDate,
                resolvedDate: resolvedDate,
                serviceRecordId: serviceRecordId,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          createCompanionCallback:
              ({
                required String id,
                required String vehicleId,
                required String title,
                Value<String?> description = const Value.absent(),
                required String identifiedDate,
                required String priority,
                Value<String> status = const Value.absent(),
                Value<int?> estimatedCost = const Value.absent(),
                Value<String?> targetDate = const Value.absent(),
                Value<String?> resolvedDate = const Value.absent(),
                Value<String?> serviceRecordId = const Value.absent(),
                required DateTime createdAt,
                required DateTime updatedAt,
                Value<int> rowid = const Value.absent(),
              }) => RepairIssuesCompanion.insert(
                id: id,
                vehicleId: vehicleId,
                title: title,
                description: description,
                identifiedDate: identifiedDate,
                priority: priority,
                status: status,
                estimatedCost: estimatedCost,
                targetDate: targetDate,
                resolvedDate: resolvedDate,
                serviceRecordId: serviceRecordId,
                createdAt: createdAt,
                updatedAt: updatedAt,
                rowid: rowid,
              ),
          withReferenceMapper: (p0) => p0
              .map(
                (e) => (
                  e.readTable<$RepairIssuesTable, RepairIssue>(table),
                  $$RepairIssuesTableReferences(db, table, e),
                ),
              )
              .toList(),
          prefetchHooksCallback:
              ({vehicleId = false, serviceRecordId = false}) {
                return PrefetchHooks(
                  db: db,
                  explicitlyWatchedTables: [],
                  addJoins:
                      <
                        T extends TableManagerState<
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic,
                          dynamic
                        >
                      >(state) {
                        if (vehicleId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.vehicleId,
                            referencedTable: $$RepairIssuesTableReferences
                                ._vehicleIdTable(db),
                            referencedColumn: $$RepairIssuesTableReferences
                                ._vehicleIdTable(db)
                                .id,
                          ) as T;
                        }
                        if (serviceRecordId) {
                          state = state.withJoin(
                            currentTable: table,
                            currentColumn: table.serviceRecordId,
                            referencedTable: $$RepairIssuesTableReferences
                                ._serviceRecordIdTable(db),
                            referencedColumn: $$RepairIssuesTableReferences
                                ._serviceRecordIdTable(db)
                                .id,
                          ) as T;
                        }

                        return state;
                      },
                  getPrefetchedDataCallback: (items) async {
                    return [];
                  },
                );
              },
        ),
      );
}

typedef $$RepairIssuesTableProcessedTableManager =
    ProcessedTableManager<
      _$AppDatabase,
      $RepairIssuesTable,
      RepairIssue,
      $$RepairIssuesTableFilterComposer,
      $$RepairIssuesTableOrderingComposer,
      $$RepairIssuesTableAnnotationComposer,
      $$RepairIssuesTableCreateCompanionBuilder,
      $$RepairIssuesTableUpdateCompanionBuilder,
      (RepairIssue, $$RepairIssuesTableReferences),
      RepairIssue,
      PrefetchHooks Function({bool vehicleId, bool serviceRecordId})
    >;

class $AppDatabaseManager {
  final _$AppDatabase _db;
  $AppDatabaseManager(this._db);
  $$VehiclesTableTableManager get vehicles =>
      $$VehiclesTableTableManager(_db, _db.vehicles);
  $$OdometerReadingsTableTableManager get odometerReadings =>
      $$OdometerReadingsTableTableManager(_db, _db.odometerReadings);
  $$AppSettingsTableTableManager get appSettings =>
      $$AppSettingsTableTableManager(_db, _db.appSettings);
  $$MaintenanceTemplatesTableTableManager get maintenanceTemplates =>
      $$MaintenanceTemplatesTableTableManager(_db, _db.maintenanceTemplates);
  $$MaintenanceSchedulesTableTableManager get maintenanceSchedules =>
      $$MaintenanceSchedulesTableTableManager(_db, _db.maintenanceSchedules);
  $$ServiceRecordsTableTableManager get serviceRecords =>
      $$ServiceRecordsTableTableManager(_db, _db.serviceRecords);
  $$MaintenanceEventsTableTableManager get maintenanceEvents =>
      $$MaintenanceEventsTableTableManager(_db, _db.maintenanceEvents);
  $$MaintenanceAdjustmentsTableTableManager get maintenanceAdjustments =>
      $$MaintenanceAdjustmentsTableTableManager(
        _db,
        _db.maintenanceAdjustments,
      );
  $$MaintenanceSnoozesTableTableManager get maintenanceSnoozes =>
      $$MaintenanceSnoozesTableTableManager(_db, _db.maintenanceSnoozes);
  $$SparePartsTableTableManager get spareParts =>
      $$SparePartsTableTableManager(_db, _db.spareParts);
  $$PartCompatibilitiesTableTableManager get partCompatibilities =>
      $$PartCompatibilitiesTableTableManager(_db, _db.partCompatibilities);
  $$ServiceItemsTableTableManager get serviceItems =>
      $$ServiceItemsTableTableManager(_db, _db.serviceItems);
  $$ServiceAttachmentsTableTableManager get serviceAttachments =>
      $$ServiceAttachmentsTableTableManager(_db, _db.serviceAttachments);
  $$RepairIssuesTableTableManager get repairIssues =>
      $$RepairIssuesTableTableManager(_db, _db.repairIssues);
}
