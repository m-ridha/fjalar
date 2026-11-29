package com.muhammadridha.fjalar.localization

import com.muhammadridha.fjalar.domain.model.AppLocale

enum class FjalarStringKey {
    NAV_BACK,
    PINNED_LOCATION,
    LOCATION_NOT_SET,
    OPERATION_FAILED,

    // App & Identity
    APP_NAME,

    // Top HUD
    HUD_SEARCH_PLACEHOLDER,
    HUD_THEME_SWITCH_LIGHT,
    HUD_THEME_SWITCH_DARK,
    HUD_LOCALE_LABEL,
    HUD_RECENTER_LOCATION,
    HUD_COMPASS_NORTH,

    // Status Pill
    STATUS_ARMED_SCHEDULED,
    STATUS_ARMED_ONE_TIME,
    STATUS_ARMED_SCHEDULED_UNKNOWN,
    STATUS_ARMED_ONE_TIME_UNKNOWN,
    DISTANCE_UNAVAILABLE,

    // Sheet & Cards
    SHEET_SAVED_TITLE,
    SHEET_ACTIVE_COUNT,
    SHEET_NEW_ALARM,
    CARD_SKIP_TODAY,
    CARD_SKIPPED_TODAY,
    CARD_ONE_TIME_TRIP,
    CARD_LOUD_AND_VIBRATE,

    // Alarm Editor
    EDITOR_TITLE,
    EDITOR_CANCEL,
    EDITOR_SAVE,
    EDITOR_DISCARD_TITLE,
    EDITOR_DISCARD_MESSAGE,
    EDITOR_DISCARD_KEEP_EDITING,
    EDITOR_DISCARD_CONFIRM,
    EDITOR_NOT_SAVED_NO_DESTINATION,
    EDITOR_NOT_SAVED_NAME_REQUIRED,
    EDITOR_NOT_SAVED_TIME_INVALID,
    EDITOR_NOT_SAVED_DIFFERENT_TIMES,
    EDITOR_NOT_SAVED_DAYS_REQUIRED,
    EDITOR_NOT_SAVED_DAYS_INVALID,
    EDITOR_NOT_SAVED_RADIUS_INVALID,
    EDITOR_ALARM_DELETED,
    EDITOR_UPDATE_FAILED,
    EDITOR_LABEL_PLACEHOLDER,
    EDITOR_START_TIME,
    EDITOR_END_TIME,
    EDITOR_ENABLE_ALARM,
    EDITOR_TIME_DIAL,
    EDITOR_TIME_KEYBOARD,
    EDITOR_TIME_CONFIRM,
    EDITOR_TIME_START_TITLE,
    EDITOR_TIME_END_TITLE,
    EDITOR_TIME_HOUR,
    EDITOR_TIME_MINUTE,
    EDITOR_TIME_INVALID,
    EDITOR_TIME_STEP_MINUS_15,
    EDITOR_TIME_STEP_PLUS_15,
    EDITOR_TRIGGER_RADIUS,
    EDITOR_MODE_ONE_TIME,
    EDITOR_MODE_SCHEDULED,
    EDITOR_ACTIVE_WINDOW,
    EDITOR_ALERT_AND_HAPTICS,
    EDITOR_LOUD_SOUND,
    EDITOR_STRONG_VIBRATE,
    EDITOR_EARPHONE_OVERRIDE,
    EDITOR_DELETE_ALARM,
    DAY_CHIP_MONDAY,
    DAY_CHIP_TUESDAY,
    DAY_CHIP_WEDNESDAY,
    DAY_CHIP_THURSDAY,
    DAY_CHIP_FRIDAY,
    DAY_CHIP_SATURDAY,
    DAY_CHIP_SUNDAY,


    // Ringing Wake-up Screen
    RINGING_IN_ZONE_BADGE,
    RINGING_HEADLINE,
    RINGING_PRIVATE_HEADLINE,
    RINGING_SNOOZE_ACTION,
    SNOOZE_NOTIFICATION_BODY,
    RINGING_OPERATION_FAILED,
    RINGING_SNOOZE_NOTIFICATIONS_REQUIRED,
    RINGING_SLIDE_TO_STOP,
    RINGING_ACCESSIBLE_PROMPT,
    RINGING_ACCESSIBLE_CONFIRM,

    // System Notifications
    NOTIF_MONITORING_TITLE,
    NOTIF_MONITORING_BODY,
    NOTIF_ALARM_APPROACHING,
    NOTIF_ACTION_SKIP_TODAY,
    NOTIF_ACTION_STOP_MONITORING,

    // Permissions
    PERM_LOCATION_TITLE,
    PERM_LOCATION_BODY,
    PERM_LOCATION_GRANT,
    PERM_LOCATION_DISMISS,
    PERM_BACKGROUND_SETTINGS_BODY,
    PERM_BACKGROUND_SETTINGS_ACTION,
    PRIVACY_POLICY_LINK,

    // Search Station Modal
    SEARCH_PLACEHOLDER,
    SEARCH_CATEGORY_ALL,
    SEARCH_CATEGORY_TRAIN,
    SEARCH_CATEGORY_BUS,
    SEARCH_CATEGORY_TRANSIT,
    SEARCH_EMPTY_TITLE,
    SEARCH_EMPTY_BODY,
    SEARCH_RECENT_EMPTY_TITLE,
    SEARCH_RECENT_EMPTY_BODY,
    SEARCH_RECENT_TITLE,
    SEARCH_QUICK_PICKS_TITLE,
    SEARCH_QUICK_PICK_CONTENT_DESC,
    SEARCH_CLEAR,

    // Bottom Navigation Tabs
    NAV_MAP,
    NAV_ALARMS,
    NAV_ADD,
    NAV_ADD_ALARM,

    // Delete Confirmation Dialog
    DIALOG_DELETE_TITLE,
    DIALOG_DELETE_MESSAGE,
    DIALOG_DELETE_CONFIRM,
    DIALOG_DELETE_CANCEL,

    // Map Pin Picker
    PICKER_TITLE,
    PICKER_CONFIRM,
    PICKER_CHANGE_PIN,
    PICKER_HINT,

    // Empty States
    ALARMS_EMPTY_TITLE,
    ALARMS_EMPTY_BODY,

    DAYS_EVERY_DAY,
    DAYS_WEEKDAYS,
    DAY_NAME_MONDAY,
    DAY_NAME_TUESDAY,
    DAY_NAME_WEDNESDAY,
    DAY_NAME_THURSDAY,
    DAY_NAME_FRIDAY,
    DAY_NAME_SATURDAY,
    DAY_NAME_SUNDAY,
    NOTIF_SCHEDULE_REMINDER_BODY,

    // Languages
    LANG_ENGLISH,
    LANG_INDONESIAN,

    // Accessibility & Screen Reader Semantics
    ACCESSIBLE_DELETE_ALARM,
    ACCESSIBLE_ARMED_STATE,
    ACCESSIBLE_COMPASS_BEARING,
    COMPASS_DIR_N,
    COMPASS_DIR_NE,
    COMPASS_DIR_E,
    COMPASS_DIR_SE,
    COMPASS_DIR_S,
    COMPASS_DIR_SW,
    COMPASS_DIR_W,
    COMPASS_DIR_NW,
    ACCESSIBLE_RADIUS_SLIDER,
    ACCESSIBLE_DAY_SELECTED,
    ACCESSIBLE_DAY_NOT_SELECTED,
    ACCESSIBLE_PICKER_CONFIRM,
    ACCESSIBLE_PICKER_CANDIDATE,
    ACCESSIBLE_STATUS_INACTIVE,
}

const val PRIVACY_POLICY_URL = "https://github.com/m-ridha/fjalar/blob/main/docs/privacy-policy.md"

object FjalarStrings {

    private val englishCatalog: Map<FjalarStringKey, String> = mapOf(
        FjalarStringKey.DAYS_EVERY_DAY to "Every day",
        FjalarStringKey.DAYS_WEEKDAYS to "Mon–Fri",
        FjalarStringKey.DAY_NAME_MONDAY to "Mon",
        FjalarStringKey.DAY_NAME_TUESDAY to "Tue",
        FjalarStringKey.DAY_NAME_WEDNESDAY to "Wed",
        FjalarStringKey.DAY_NAME_THURSDAY to "Thu",
        FjalarStringKey.DAY_NAME_FRIDAY to "Fri",
        FjalarStringKey.DAY_NAME_SATURDAY to "Sat",
        FjalarStringKey.DAY_NAME_SUNDAY to "Sun",
        FjalarStringKey.NOTIF_SCHEDULE_REMINDER_BODY to "Open the app to check your scheduled alarm.",
        FjalarStringKey.DAY_CHIP_MONDAY to "Mo",
        FjalarStringKey.DAY_CHIP_TUESDAY to "Tu",
        FjalarStringKey.DAY_CHIP_WEDNESDAY to "We",
        FjalarStringKey.DAY_CHIP_THURSDAY to "Th",
        FjalarStringKey.DAY_CHIP_FRIDAY to "Fr",
        FjalarStringKey.DAY_CHIP_SATURDAY to "Sa",
        FjalarStringKey.DAY_CHIP_SUNDAY to "Su",
        FjalarStringKey.NAV_BACK to "← Back",
        FjalarStringKey.PINNED_LOCATION to "Destination",
        FjalarStringKey.LOCATION_NOT_SET to "📍 Not set",
        FjalarStringKey.OPERATION_FAILED to "Could not complete the action. Try again.",

        FjalarStringKey.APP_NAME to "Wake Me at",

        FjalarStringKey.HUD_SEARCH_PLACEHOLDER to "Search places…",
        FjalarStringKey.HUD_THEME_SWITCH_LIGHT to "Switch to light mode",
        FjalarStringKey.HUD_THEME_SWITCH_DARK to "Switch to dark mode",
        FjalarStringKey.HUD_LOCALE_LABEL to "Language: English (EN)",
        FjalarStringKey.HUD_RECENTER_LOCATION to "Show my location",
        FjalarStringKey.HUD_COMPASS_NORTH to "Face north",

        FjalarStringKey.STATUS_ARMED_SCHEDULED to "Armed: %1\$s • %2\$s away • %3\$s–%4\$s",
        FjalarStringKey.STATUS_ARMED_SCHEDULED_UNKNOWN to "Armed: %1\$s • Location unavailable • %2\$s–%3\$s",
        FjalarStringKey.STATUS_ARMED_ONE_TIME_UNKNOWN to "Armed: %1\$s • Location unavailable",
        FjalarStringKey.DISTANCE_UNAVAILABLE to "Distance unavailable",
        FjalarStringKey.STATUS_ARMED_ONE_TIME to "Armed: %1\$s • %2\$s away",

        FjalarStringKey.SHEET_SAVED_TITLE to "Saved Alarms",
        FjalarStringKey.SHEET_ACTIVE_COUNT to "%1\$d Active",
        FjalarStringKey.SHEET_NEW_ALARM to "+ New",
        FjalarStringKey.CARD_SKIP_TODAY to "Skip next scheduled alarm",
        FjalarStringKey.CARD_SKIPPED_TODAY to "Done for this window",
        FjalarStringKey.CARD_ONE_TIME_TRIP to "One-time trip • %1\$s radius",
        FjalarStringKey.CARD_LOUD_AND_VIBRATE to "Sound + vibration",

        FjalarStringKey.EDITOR_TITLE to "Configure Alarm",
        FjalarStringKey.EDITOR_CANCEL to "Cancel",
        FjalarStringKey.EDITOR_SAVE to "Save",
        FjalarStringKey.EDITOR_DISCARD_TITLE to "Discard changes?",
        FjalarStringKey.EDITOR_DISCARD_MESSAGE to "Your unsaved changes will be lost.",
        FjalarStringKey.EDITOR_DISCARD_KEEP_EDITING to "Keep editing",
        FjalarStringKey.EDITOR_DISCARD_CONFIRM to "Discard",
        FjalarStringKey.EDITOR_NOT_SAVED_NO_DESTINATION to "Choose a destination. Changes were not saved.",
        FjalarStringKey.EDITOR_NOT_SAVED_NAME_REQUIRED to "Enter an alarm name. Changes were not saved.",
        FjalarStringKey.EDITOR_NOT_SAVED_TIME_INVALID to "Enter valid start and end times. Changes were not saved.",
        FjalarStringKey.EDITOR_NOT_SAVED_DIFFERENT_TIMES to "Start and end times must differ. Changes were not saved.",
        FjalarStringKey.EDITOR_NOT_SAVED_DAYS_REQUIRED to "Choose at least one day. Changes were not saved.",
        FjalarStringKey.EDITOR_NOT_SAVED_DAYS_INVALID to "Day selection is unsupported. Changes were not saved.",
        FjalarStringKey.EDITOR_NOT_SAVED_RADIUS_INVALID to "Choose a radius from 50 m to 10 km. Changes were not saved.",
        FjalarStringKey.EDITOR_ALARM_DELETED to "This alarm no longer exists.",
        FjalarStringKey.EDITOR_UPDATE_FAILED to "Could not finish updating the alarm. Try again.",
        FjalarStringKey.EDITOR_LABEL_PLACEHOLDER to "e.g. Manggarai Station",
        FjalarStringKey.EDITOR_START_TIME to "Start: %1\$s",
        FjalarStringKey.EDITOR_END_TIME to "End: %1\$s",
        FjalarStringKey.EDITOR_ENABLE_ALARM to "Enable Alarm",
        FjalarStringKey.EDITOR_TIME_DIAL to "Use clock dial",
        FjalarStringKey.EDITOR_TIME_KEYBOARD to "Use keyboard",
        FjalarStringKey.EDITOR_TIME_CONFIRM to "Confirm",
        FjalarStringKey.EDITOR_TIME_START_TITLE to "Start time",
        FjalarStringKey.EDITOR_TIME_END_TITLE to "End time",
        FjalarStringKey.EDITOR_TIME_HOUR to "Hour",
        FjalarStringKey.EDITOR_TIME_MINUTE to "Minute",
        FjalarStringKey.EDITOR_TIME_INVALID to "Enter an hour from 00–23 and minutes from 00–59.",
        FjalarStringKey.EDITOR_TIME_STEP_MINUS_15 to "-15m",
        FjalarStringKey.EDITOR_TIME_STEP_PLUS_15 to "+15m",
        FjalarStringKey.EDITOR_TRIGGER_RADIUS to "Trigger Radius",
        FjalarStringKey.EDITOR_MODE_ONE_TIME to "One-time trip",
        FjalarStringKey.EDITOR_MODE_SCHEDULED to "Scheduled",
        FjalarStringKey.EDITOR_ACTIVE_WINDOW to "Active Window (%1\$s – %2\$s)",
        FjalarStringKey.EDITOR_ALERT_AND_HAPTICS to "Sound and vibration",
        FjalarStringKey.EDITOR_LOUD_SOUND to "Sound",
        FjalarStringKey.EDITOR_STRONG_VIBRATE to "Vibration",
        FjalarStringKey.EDITOR_EARPHONE_OVERRIDE to "Rings in Earphones + Speaker",
        FjalarStringKey.EDITOR_DELETE_ALARM to "Delete Alarm",

        FjalarStringKey.RINGING_IN_ZONE_BADGE to "%1\$s from destination",
        FjalarStringKey.RINGING_PRIVATE_HEADLINE to "Wake Up!",
        FjalarStringKey.RINGING_HEADLINE to "Wake up! %1\$s",
        FjalarStringKey.RINGING_SNOOZE_NOTIFICATIONS_REQUIRED to "Enable notification alerts and sound in system settings to snooze, then try again.",
        FjalarStringKey.RINGING_OPERATION_FAILED to "Could not stop the alarm. Please try again.",
        FjalarStringKey.RINGING_SNOOZE_ACTION to "Snooze (+2 min)",
        FjalarStringKey.SNOOZE_NOTIFICATION_BODY to "Snooze ended. Open the app to stop the alarm.",
        FjalarStringKey.RINGING_SLIDE_TO_STOP to "Slide to Stop Alarm",
        FjalarStringKey.RINGING_ACCESSIBLE_PROMPT to "Activate to prepare to stop alarm",
        FjalarStringKey.RINGING_ACCESSIBLE_CONFIRM to "Activate again to stop alarm",

        FjalarStringKey.NOTIF_MONITORING_TITLE to "Monitoring alarm destination",
        FjalarStringKey.NOTIF_MONITORING_BODY to "Active: %1\$s • %2\$s remaining",
        FjalarStringKey.NOTIF_ALARM_APPROACHING to "Alarm: %1\$s",
        FjalarStringKey.NOTIF_ACTION_SKIP_TODAY to "Skip Today",
        FjalarStringKey.NOTIF_ACTION_STOP_MONITORING to "Stop Monitoring",

        FjalarStringKey.PERM_LOCATION_TITLE to "Allow Background Location for Wake-Up Alarms",
        FjalarStringKey.PERM_LOCATION_BODY to "Wake Me at collects location data to enable destination wake-up alarms even when the app is closed or not in use, only while an alarm is armed. Distances are calculated on your phone. Online map requests may reveal the viewed area to the map provider.",
        FjalarStringKey.PERM_LOCATION_GRANT to "Grant Permission",
        FjalarStringKey.PERM_LOCATION_DISMISS to "Dismiss",
        FjalarStringKey.PERM_BACKGROUND_SETTINGS_BODY to "Choose %s in the system location permission settings. You can skip this step and keep using the map, but scheduled alarms need background location.",
        FjalarStringKey.PERM_BACKGROUND_SETTINGS_ACTION to "Continue",
        FjalarStringKey.PRIVACY_POLICY_LINK to "Privacy Policy",

        FjalarStringKey.SEARCH_PLACEHOLDER to "Search stations or places…",
        FjalarStringKey.SEARCH_CATEGORY_ALL to "All",
        FjalarStringKey.SEARCH_CATEGORY_TRAIN to "Rail / MRT",
        FjalarStringKey.SEARCH_CATEGORY_BUS to "Bus Stop",
        FjalarStringKey.SEARCH_CATEGORY_TRANSIT to "Transit",
        FjalarStringKey.SEARCH_EMPTY_TITLE to "No places found",
        FjalarStringKey.SEARCH_EMPTY_BODY to "Try another name or check the spelling.",
        FjalarStringKey.SEARCH_RECENT_EMPTY_TITLE to "No recent destinations in this category",
        FjalarStringKey.SEARCH_RECENT_EMPTY_BODY to "Try another category or type to search.",
        FjalarStringKey.SEARCH_RECENT_TITLE to "Search places",
        FjalarStringKey.SEARCH_QUICK_PICKS_TITLE to "Recent destinations",
        FjalarStringKey.SEARCH_QUICK_PICK_CONTENT_DESC to "%s, recent destination",
        FjalarStringKey.SEARCH_CLEAR to "Clear search",

        FjalarStringKey.NAV_MAP to "Map",
        FjalarStringKey.NAV_ALARMS to "Alarms",
        FjalarStringKey.NAV_ADD to "Add",
        FjalarStringKey.NAV_ADD_ALARM to "Add Alarm",

        FjalarStringKey.DIALOG_DELETE_TITLE to "Delete Alarm?",
        FjalarStringKey.DIALOG_DELETE_MESSAGE to "Are you sure you want to delete '%s'?",
        FjalarStringKey.DIALOG_DELETE_CONFIRM to "Delete",
        FjalarStringKey.DIALOG_DELETE_CANCEL to "Cancel",

        FjalarStringKey.PICKER_TITLE to "Select Destination Pin",
        FjalarStringKey.PICKER_CONFIRM to "Choose destination",
        FjalarStringKey.PICKER_CHANGE_PIN to "Choose destination",
        FjalarStringKey.PICKER_HINT to "Tap the map or search to choose a destination",

        FjalarStringKey.ALARMS_EMPTY_TITLE to "No Alarms Yet",
        FjalarStringKey.ALARMS_EMPTY_BODY to "Tap + Add Alarm to set your first wake-up alarm.",

        FjalarStringKey.LANG_ENGLISH to "English (EN)",
        FjalarStringKey.LANG_INDONESIAN to "Bahasa Indonesia (ID)",

        FjalarStringKey.ACCESSIBLE_DELETE_ALARM to "Delete alarm %s",
        FjalarStringKey.ACCESSIBLE_ARMED_STATE to "Commute monitoring active",
        FjalarStringKey.ACCESSIBLE_COMPASS_BEARING to "Compass pointing %1\$d degrees %2\$s, tap to reset north",
        FjalarStringKey.COMPASS_DIR_N to "north",
        FjalarStringKey.COMPASS_DIR_NE to "north-east",
        FjalarStringKey.COMPASS_DIR_E to "east",
        FjalarStringKey.COMPASS_DIR_SE to "south-east",
        FjalarStringKey.COMPASS_DIR_S to "south",
        FjalarStringKey.COMPASS_DIR_SW to "south-west",
        FjalarStringKey.COMPASS_DIR_W to "west",
        FjalarStringKey.COMPASS_DIR_NW to "north-west",
        FjalarStringKey.ACCESSIBLE_RADIUS_SLIDER to "Trigger radius: %s",
        FjalarStringKey.ACCESSIBLE_DAY_SELECTED to "selected",
        FjalarStringKey.ACCESSIBLE_DAY_NOT_SELECTED to "not selected",
        FjalarStringKey.ACCESSIBLE_PICKER_CONFIRM to "Confirm destination %s",
        FjalarStringKey.ACCESSIBLE_PICKER_CANDIDATE to "Candidate destination at %s",
        FjalarStringKey.ACCESSIBLE_STATUS_INACTIVE to "inactive",
    )

    private val indonesianCatalog: Map<FjalarStringKey, String> = mapOf(
        FjalarStringKey.DAYS_EVERY_DAY to "Setiap hari",
        FjalarStringKey.DAYS_WEEKDAYS to "Sn–Jm",
        FjalarStringKey.DAY_NAME_MONDAY to "Sn",
        FjalarStringKey.DAY_NAME_TUESDAY to "Sl",
        FjalarStringKey.DAY_NAME_WEDNESDAY to "Rb",
        FjalarStringKey.DAY_NAME_THURSDAY to "Km",
        FjalarStringKey.DAY_NAME_FRIDAY to "Jm",
        FjalarStringKey.DAY_NAME_SATURDAY to "Sb",
        FjalarStringKey.DAY_NAME_SUNDAY to "Mg",
        FjalarStringKey.NOTIF_SCHEDULE_REMINDER_BODY to "Buka aplikasi untuk memeriksa alarm terjadwal.",
        FjalarStringKey.DAY_CHIP_MONDAY to "Sn",
        FjalarStringKey.DAY_CHIP_TUESDAY to "Sl",
        FjalarStringKey.DAY_CHIP_WEDNESDAY to "Rb",
        FjalarStringKey.DAY_CHIP_THURSDAY to "Km",
        FjalarStringKey.DAY_CHIP_FRIDAY to "Jm",
        FjalarStringKey.DAY_CHIP_SATURDAY to "Sb",
        FjalarStringKey.DAY_CHIP_SUNDAY to "Mg",
        FjalarStringKey.NAV_BACK to "← Kembali",
        FjalarStringKey.PINNED_LOCATION to "Tujuan",
        FjalarStringKey.LOCATION_NOT_SET to "📍 Belum ditentukan",
        FjalarStringKey.OPERATION_FAILED to "Tindakan belum selesai. Coba lagi.",

        FjalarStringKey.APP_NAME to "Bangunkan Saya di",

        FjalarStringKey.HUD_SEARCH_PLACEHOLDER to "Cari tempat…",
        FjalarStringKey.HUD_THEME_SWITCH_LIGHT to "Beralih ke mode terang",
        FjalarStringKey.HUD_THEME_SWITCH_DARK to "Beralih ke mode gelap",
        FjalarStringKey.HUD_LOCALE_LABEL to "Bahasa: Indonesia (ID)",
        FjalarStringKey.HUD_COMPASS_NORTH to "Arahkan peta ke utara",
        FjalarStringKey.HUD_RECENTER_LOCATION to "Tampilkan lokasi saya",

        FjalarStringKey.STATUS_ARMED_SCHEDULED to "Aktif: %1\$s • %2\$s lagi • %3\$s–%4\$s",
        FjalarStringKey.STATUS_ARMED_SCHEDULED_UNKNOWN to "Aktif: %1\$s • Lokasi tidak tersedia • %2\$s–%3\$s",
        FjalarStringKey.STATUS_ARMED_ONE_TIME_UNKNOWN to "Aktif: %1\$s • Lokasi tidak tersedia",
        FjalarStringKey.DISTANCE_UNAVAILABLE to "Jarak tidak tersedia",
        FjalarStringKey.STATUS_ARMED_ONE_TIME to "Aktif: %1\$s • %2\$s lagi",

        FjalarStringKey.SHEET_SAVED_TITLE to "Alarm tersimpan",
        FjalarStringKey.SHEET_ACTIVE_COUNT to "%1\$d aktif",
        FjalarStringKey.SHEET_NEW_ALARM to "+ Baru",
        FjalarStringKey.CARD_SKIP_TODAY to "Lewati alarm berikutnya",
        FjalarStringKey.CARD_SKIPPED_TODAY to "Selesai untuk periode ini",
        FjalarStringKey.CARD_ONE_TIME_TRIP to "Sekali jalan • radius %1\$s",
        FjalarStringKey.CARD_LOUD_AND_VIBRATE to "Suara + getaran",

        FjalarStringKey.EDITOR_TITLE to "Atur alarm",
        FjalarStringKey.EDITOR_CANCEL to "Batal",
        FjalarStringKey.EDITOR_SAVE to "Simpan",
        FjalarStringKey.EDITOR_DISCARD_TITLE to "Buang perubahan?",
        FjalarStringKey.EDITOR_DISCARD_MESSAGE to "Perubahan yang belum disimpan akan hilang.",
        FjalarStringKey.EDITOR_DISCARD_KEEP_EDITING to "Lanjut mengedit",
        FjalarStringKey.EDITOR_DISCARD_CONFIRM to "Buang",
        FjalarStringKey.EDITOR_NOT_SAVED_NO_DESTINATION to "Pilih tujuan. Perubahan tidak disimpan.",
        FjalarStringKey.EDITOR_NOT_SAVED_NAME_REQUIRED to "Isi nama alarm. Perubahan tidak disimpan.",
        FjalarStringKey.EDITOR_NOT_SAVED_TIME_INVALID to "Masukkan waktu mulai dan selesai yang valid. Perubahan tidak disimpan.",
        FjalarStringKey.EDITOR_NOT_SAVED_DIFFERENT_TIMES to "Waktu mulai dan selesai harus berbeda. Perubahan tidak disimpan.",
        FjalarStringKey.EDITOR_NOT_SAVED_DAYS_REQUIRED to "Pilih setidaknya satu hari. Perubahan tidak disimpan.",
        FjalarStringKey.EDITOR_NOT_SAVED_DAYS_INVALID to "Pilihan hari tidak didukung. Perubahan tidak disimpan.",
        FjalarStringKey.EDITOR_NOT_SAVED_RADIUS_INVALID to "Pilih radius antara 50 m dan 10 km. Perubahan tidak disimpan.",
        FjalarStringKey.EDITOR_ALARM_DELETED to "Alarm ini sudah tidak ada.",
        FjalarStringKey.EDITOR_UPDATE_FAILED to "Alarm belum berhasil diperbarui. Coba lagi.",
        FjalarStringKey.EDITOR_LABEL_PLACEHOLDER to "Mis. Stasiun Manggarai",
        FjalarStringKey.EDITOR_START_TIME to "Mulai: %1\$s",
        FjalarStringKey.EDITOR_END_TIME to "Selesai: %1\$s",
        FjalarStringKey.EDITOR_ENABLE_ALARM to "Aktifkan alarm",
        FjalarStringKey.EDITOR_TIME_DIAL to "Gunakan jam",
        FjalarStringKey.EDITOR_TIME_KEYBOARD to "Gunakan papan ketik",
        FjalarStringKey.EDITOR_TIME_CONFIRM to "Konfirmasi",
        FjalarStringKey.EDITOR_TIME_START_TITLE to "Waktu mulai",
        FjalarStringKey.EDITOR_TIME_END_TITLE to "Waktu selesai",
        FjalarStringKey.EDITOR_TIME_HOUR to "Jam",
        FjalarStringKey.EDITOR_TIME_MINUTE to "Menit",
        FjalarStringKey.EDITOR_TIME_INVALID to "Masukkan jam 00–23 dan menit 00–59.",
        FjalarStringKey.EDITOR_TIME_STEP_MINUS_15 to "-15m",
        FjalarStringKey.EDITOR_TIME_STEP_PLUS_15 to "+15m",
        FjalarStringKey.EDITOR_TRIGGER_RADIUS to "Radius alarm",
        FjalarStringKey.EDITOR_MODE_ONE_TIME to "Sekali jalan",
        FjalarStringKey.EDITOR_MODE_SCHEDULED to "Terjadwal",
        FjalarStringKey.EDITOR_ACTIVE_WINDOW to "Waktu aktif (%1\$s – %2\$s)",
        FjalarStringKey.EDITOR_ALERT_AND_HAPTICS to "Suara dan getaran",
        FjalarStringKey.EDITOR_LOUD_SOUND to "Suara",
        FjalarStringKey.EDITOR_STRONG_VIBRATE to "Getaran",
        FjalarStringKey.EDITOR_EARPHONE_OVERRIDE to "Bunyi di Earphone + Speaker",
        FjalarStringKey.EDITOR_DELETE_ALARM to "Hapus alarm",

        FjalarStringKey.RINGING_IN_ZONE_BADGE to "%1\$s dari tujuan",
        FjalarStringKey.RINGING_PRIVATE_HEADLINE to "Bangun!",
        FjalarStringKey.RINGING_HEADLINE to "Bangun! %1\$s",
        FjalarStringKey.RINGING_SNOOZE_NOTIFICATIONS_REQUIRED to "Aktifkan notifikasi dan suara di pengaturan sistem untuk menunda alarm, lalu coba lagi.",
        FjalarStringKey.RINGING_OPERATION_FAILED to "Alarm gagal dihentikan. Silakan coba lagi.",
        FjalarStringKey.RINGING_SNOOZE_ACTION to "Tunda (+2 mnt)",
        FjalarStringKey.SNOOZE_NOTIFICATION_BODY to "Waktu tunda selesai. Buka aplikasi untuk menghentikan alarm.",
        FjalarStringKey.RINGING_SLIDE_TO_STOP to "Geser untuk mematikan alarm",
        FjalarStringKey.RINGING_ACCESSIBLE_PROMPT to "Aktifkan untuk bersiap mematikan alarm",
        FjalarStringKey.RINGING_ACCESSIBLE_CONFIRM to "Aktifkan lagi untuk mematikan alarm",

        FjalarStringKey.NOTIF_MONITORING_TITLE to "Memantau tujuan alarm",
        FjalarStringKey.NOTIF_MONITORING_BODY to "Aktif: %1\$s • %2\$s lagi",
        FjalarStringKey.NOTIF_ALARM_APPROACHING to "Alarm: %1\$s",
        FjalarStringKey.NOTIF_ACTION_SKIP_TODAY to "Lewati Hari Ini",
        FjalarStringKey.NOTIF_ACTION_STOP_MONITORING to "Hentikan",

        FjalarStringKey.PERM_LOCATION_TITLE to "Izinkan lokasi latar belakang untuk alarm tujuan",
        FjalarStringKey.PERM_LOCATION_BODY to "Bangunkan Saya di menggunakan data lokasi untuk mengaktifkan alarm tujuan meskipun aplikasi ditutup atau tidak digunakan, hanya saat alarm aktif. Jarak dihitung di ponsel. Penyedia peta daring dapat mengetahui area yang ditampilkan.",
        FjalarStringKey.PERM_LOCATION_GRANT to "Izinkan akses",
        FjalarStringKey.PERM_LOCATION_DISMISS to "Abaikan",
        FjalarStringKey.PERM_BACKGROUND_SETTINGS_BODY to "Pilih %s di pengaturan izin lokasi sistem. Peta tetap dapat digunakan tanpa izin ini, tetapi alarm terjadwal memerlukan lokasi latar belakang.",
        FjalarStringKey.PERM_BACKGROUND_SETTINGS_ACTION to "Lanjutkan",
        FjalarStringKey.PRIVACY_POLICY_LINK to "Kebijakan Privasi",

        FjalarStringKey.SEARCH_PLACEHOLDER to "Cari stasiun atau tempat…",
        FjalarStringKey.SEARCH_CATEGORY_ALL to "Semua",
        FjalarStringKey.SEARCH_CATEGORY_TRAIN to "Kereta / MRT",
        FjalarStringKey.SEARCH_CATEGORY_BUS to "Halte Bus",
        FjalarStringKey.SEARCH_CATEGORY_TRANSIT to "Transit",
        FjalarStringKey.SEARCH_EMPTY_TITLE to "Tempat tidak ditemukan",
        FjalarStringKey.SEARCH_EMPTY_BODY to "Coba nama lain atau periksa ejaannya.",
        FjalarStringKey.SEARCH_RECENT_EMPTY_TITLE to "Tidak ada tujuan terakhir di kategori ini",
        FjalarStringKey.SEARCH_RECENT_EMPTY_BODY to "Coba kategori lain atau ketik untuk mencari.",
        FjalarStringKey.SEARCH_RECENT_TITLE to "Cari tempat",
        FjalarStringKey.SEARCH_QUICK_PICKS_TITLE to "Tujuan terakhir",
        FjalarStringKey.SEARCH_QUICK_PICK_CONTENT_DESC to "%s, tujuan terakhir",
        FjalarStringKey.SEARCH_CLEAR to "Hapus pencarian",

        FjalarStringKey.NAV_MAP to "Peta",
        FjalarStringKey.NAV_ALARMS to "Alarm",
        FjalarStringKey.NAV_ADD to "Tambah",
        FjalarStringKey.NAV_ADD_ALARM to "Tambah alarm",

        FjalarStringKey.DIALOG_DELETE_TITLE to "Hapus alarm?",
        FjalarStringKey.DIALOG_DELETE_MESSAGE to "Hapus alarm '%s'?",
        FjalarStringKey.DIALOG_DELETE_CONFIRM to "Hapus",
        FjalarStringKey.DIALOG_DELETE_CANCEL to "Batal",

        FjalarStringKey.PICKER_TITLE to "Pilih Titik Tujuan",
        FjalarStringKey.PICKER_CONFIRM to "Pilih tujuan",
        FjalarStringKey.PICKER_CHANGE_PIN to "Pilih tujuan",
        FjalarStringKey.PICKER_HINT to "Ketuk peta atau cari untuk memilih tujuan",

        FjalarStringKey.ALARMS_EMPTY_TITLE to "Belum ada alarm",
        FjalarStringKey.ALARMS_EMPTY_BODY to "Ketuk + Tambah alarm untuk membuat alarm pertama.",

        FjalarStringKey.LANG_ENGLISH to "English (EN)",
        FjalarStringKey.LANG_INDONESIAN to "Bahasa Indonesia (ID)",

        FjalarStringKey.ACCESSIBLE_DELETE_ALARM to "Hapus alarm %s",
        FjalarStringKey.ACCESSIBLE_ARMED_STATE to "Pemantauan komuter aktif",
        FjalarStringKey.ACCESSIBLE_COMPASS_BEARING to "Kompas mengarah %1\$d derajat %2\$s, ketuk untuk atur ulang utara",
        FjalarStringKey.COMPASS_DIR_N to "utara",
        FjalarStringKey.COMPASS_DIR_NE to "timur laut",
        FjalarStringKey.COMPASS_DIR_E to "timur",
        FjalarStringKey.COMPASS_DIR_SE to "tenggara",
        FjalarStringKey.COMPASS_DIR_S to "selatan",
        FjalarStringKey.COMPASS_DIR_SW to "barat daya",
        FjalarStringKey.COMPASS_DIR_W to "barat",
        FjalarStringKey.COMPASS_DIR_NW to "barat laut",
        FjalarStringKey.ACCESSIBLE_RADIUS_SLIDER to "Radius pemantauan: %s",
        FjalarStringKey.ACCESSIBLE_DAY_SELECTED to "dipilih",
        FjalarStringKey.ACCESSIBLE_DAY_NOT_SELECTED to "tidak dipilih",
        FjalarStringKey.ACCESSIBLE_PICKER_CONFIRM to "Konfirmasi tujuan %s",
        FjalarStringKey.ACCESSIBLE_PICKER_CANDIDATE to "Tujuan kandidat di %s",
        FjalarStringKey.ACCESSIBLE_STATUS_INACTIVE to "tidak aktif",
    )

    fun get(key: FjalarStringKey, locale: AppLocale, vararg args: Any): String {
        val template = rawTemplate(key, locale) ?: englishCatalog[key] ?: key.name
        return formatTemplate(template, args)
    }

    internal fun rawTemplate(key: FjalarStringKey, locale: AppLocale): String? = when (locale) {
        AppLocale.EN -> englishCatalog[key]
        AppLocale.ID -> indonesianCatalog[key]
    }

    private fun formatTemplate(template: String, args: Array<out Any>): String {
        if (args.isEmpty()) return template
        var nextArgument = 0
        // Match only the original template. Inserted user text is never scanned again.
        val placeholders = Regex("%([0-9]+\\$)?[a-zA-Z]")
        return placeholders.replace(template) { match ->
            val position = match.groupValues[1]
            val index = if (position.isEmpty()) nextArgument++ else position.dropLast(1).toInt() - 1
            args.getOrNull(index)?.toString() ?: match.value
        }
    }

    fun compassDirectionKey(bearing: Double): FjalarStringKey {
        val normalized = ((bearing % 360.0) + 360.0) % 360.0
        return when (normalized) {
            in 337.5..360.0, in 0.0..<22.5 -> FjalarStringKey.COMPASS_DIR_N
            in 22.5..<67.5 -> FjalarStringKey.COMPASS_DIR_NE
            in 67.5..<112.5 -> FjalarStringKey.COMPASS_DIR_E
            in 112.5..<157.5 -> FjalarStringKey.COMPASS_DIR_SE
            in 157.5..<202.5 -> FjalarStringKey.COMPASS_DIR_S
            in 202.5..<247.5 -> FjalarStringKey.COMPASS_DIR_SW
            in 247.5..<292.5 -> FjalarStringKey.COMPASS_DIR_W
            else -> FjalarStringKey.COMPASS_DIR_NW
        }
    }
}

fun compassDirectionKey(bearing: Double): FjalarStringKey = FjalarStrings.compassDirectionKey(bearing)

