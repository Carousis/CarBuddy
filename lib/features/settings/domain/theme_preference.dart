enum ThemePreference {
  system('System'),
  light('Light'),
  dark('Dark');

  const ThemePreference(this.label);
  final String label;

  static ThemePreference parse(String value) =>
      values.firstWhere((theme) => theme.name == value);
}
