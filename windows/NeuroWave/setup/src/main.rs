//! NeuroWave Studio - Windows-Installer (in Rust).
//!
//! Enthaelt die Anwendung als eingebettete Payload, installiert sie nach
//! `%LOCALAPPDATA%\Programs\NeuroWave Studio`, legt Startmenue- und
//! Desktop-Verknuepfungen an und registriert sich in "Apps & Features".
//!
//! Das gleiche Programm dient als Deinstallationsroutine (`--uninstall`).

#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

use std::path::{Path, PathBuf};

// ---------------------------------------------------------------------------
// Eingebettete Anwendung
// ---------------------------------------------------------------------------

/// Die gebaute Anwendung (`target/release/NeuroWave.exe`), zur Uebersetzungszeit
/// in den Installer eingebettet. Der Build laeuft ueber `build-installer.ps1`.
static APP_BYTES: &[u8] = include_bytes!(concat!(
    env!("CARGO_MANIFEST_DIR"),
    "/../target/release/NeuroWave.exe"
));

const APP_NAME: &str = "NeuroWave Studio";
const APP_EXE: &str = "NeuroWave.exe";
const UNINST_EXE: &str = "uninstall.exe";
const VERSION: &str = "1.0.0";
const PUBLISHER: &str = "NeuroWave Studio";
const UNINSTALL_KEY: &str = r"Software\Microsoft\Windows\CurrentVersion\Uninstall\NeuroWave Studio";

// ---------------------------------------------------------------------------
// Pfade
// ---------------------------------------------------------------------------

fn local_appdata() -> PathBuf {
    PathBuf::from(std::env::var("LOCALAPPDATA").unwrap_or_else(|_| ".".into()))
}

fn appdata() -> PathBuf {
    PathBuf::from(std::env::var("APPDATA").unwrap_or_else(|_| ".".into()))
}

fn default_install_dir() -> PathBuf {
    local_appdata().join("Programs").join("NeuroWave Studio")
}

fn start_menu_dir() -> PathBuf {
    appdata()
        .join("Microsoft")
        .join("Windows")
        .join("Start Menu")
        .join("Programs")
}

fn desktop_dir() -> PathBuf {
    let up = std::env::var("USERPROFILE").unwrap_or_else(|_| ".".into());
    let p = PathBuf::from(up).join("Desktop");
    if p.exists() {
        p
    } else {
        appdata().join("Desktop")
    }
}

// ---------------------------------------------------------------------------
// Installation
// ---------------------------------------------------------------------------

#[derive(Default, Clone)]
pub struct Options {
    pub dir: PathBuf,
    pub desktop_shortcut: bool,
    pub startmenu_shortcut: bool,
    pub launch_after: bool,
}

pub fn install(opts: &Options, mut log: impl FnMut(&str, bool)) -> Result<(), String> {
    let dir = &opts.dir;

    log(&format!("Erstelle Ordner: {}", dir.display()), true);
    std::fs::create_dir_all(dir).map_err(|e| format!("Ordner konnte nicht erstellt werden: {e}"))?;

    let exe_path = dir.join(APP_EXE);
    log(&format!("Schreibe {}", APP_EXE), true);
    std::fs::write(&exe_path, APP_BYTES)
        .map_err(|e| format!("Anwendung konnte nicht geschrieben werden: {e}"))?;

    log(&format!("Schreibe {}", UNINST_EXE), true);
    if let Ok(self_exe) = std::env::current_exe() {
        let _ = std::fs::copy(&self_exe, dir.join(UNINST_EXE));
    }

    // Verknuepfungen
    if opts.startmenu_shortcut {
        let lnk = start_menu_dir().join(format!("{APP_NAME}.lnk"));
        log("Erstelle Startmenue-Verknuepfung", true);
        if let Some(p) = lnk.parent() {
            let _ = std::fs::create_dir_all(p);
        }
        if let Err(e) = make_shortcut(&exe_path, &lnk, dir) {
            log(&format!("Hinweis: Startmenue-Verknuepfung fehlgeschlagen ({e})"), false);
        }
    }
    if opts.desktop_shortcut {
        let lnk = desktop_dir().join(format!("{APP_NAME}.lnk"));
        log("Erstelle Desktop-Verknuepfung", true);
        if let Err(e) = make_shortcut(&exe_path, &lnk, dir) {
            log(&format!("Hinweis: Desktop-Verknuepfung fehlgeschlagen ({e})"), false);
        }
    }

    // Registry (Apps & Features)
    log("Registriere in Apps & Features", true);
    if let Err(e) = write_registry(dir) {
        log(&format!("Hinweis: Registry-Eintrag fehlgeschlagen ({e})"), false);
    }

    log("Installation abgeschlossen", true);
    Ok(())
}

fn make_shortcut(target: &Path, lnk: &Path, workdir: &Path) -> Result<(), String> {
    let mut sl = mslnk::ShellLink::new(target).map_err(|e| e.to_string())?;
    sl.set_working_dir(Some(workdir.to_string_lossy().to_string()));
    sl.set_icon_location(Some(target.to_string_lossy().to_string()));
    sl.set_name(Some(APP_NAME.to_string()));
    sl.create_lnk(lnk).map_err(|e| e.to_string())
}

fn write_registry(dir: &Path) -> Result<(), String> {
    use winreg::enums::*;
    use winreg::RegKey;

    let hkcu = RegKey::predef(HKEY_CURRENT_USER);
    let (key, _) = hkcu
        .create_subkey(UNINSTALL_KEY)
        .map_err(|e| e.to_string())?;

    let exe = dir.join(APP_EXE);
    let uninst = dir.join(UNINST_EXE);
    let size_kb: u32 = ((APP_BYTES.len() as u64) / 1024) as u32;

    key.set_value("DisplayName", &APP_NAME).map_err(|e| e.to_string())?;
    key.set_value("DisplayVersion", &VERSION).map_err(|e| e.to_string())?;
    key.set_value("Publisher", &PUBLISHER).map_err(|e| e.to_string())?;
    key.set_value("InstallLocation", &dir.to_string_lossy().to_string())
        .map_err(|e| e.to_string())?;
    key.set_value("DisplayIcon", &format!("{},0", exe.display()))
        .map_err(|e| e.to_string())?;
    key.set_value(
        "UninstallString",
        &format!("\"{}\" --uninstall", uninst.display()),
    )
    .map_err(|e| e.to_string())?;
    key.set_value("QuietUninstallString", &format!("\"{}\" --uninstall --silent", uninst.display()))
        .map_err(|e| e.to_string())?;
    key.set_value("NoModify", &1u32).map_err(|e| e.to_string())?;
    key.set_value("NoRepair", &1u32).map_err(|e| e.to_string())?;
    key.set_value("EstimatedSize", &size_kb).map_err(|e| e.to_string())?;
    Ok(())
}

// ---------------------------------------------------------------------------
// Deinstallation
// ---------------------------------------------------------------------------

pub fn uninstall(mut log: impl FnMut(&str, bool)) -> Result<(), String> {
    let dir = std::env::current_exe()
        .ok()
        .and_then(|p| p.parent().map(|d| d.to_path_buf()))
        .unwrap_or_else(default_install_dir);

    log("Entferne Verknuepfungen", true);
    let _ = std::fs::remove_file(start_menu_dir().join(format!("{APP_NAME}.lnk")));
    let _ = std::fs::remove_file(desktop_dir().join(format!("{APP_NAME}.lnk")));

    log("Entferne Registry-Eintrag", true);
    {
        use winreg::enums::*;
        use winreg::RegKey;
        let hkcu = RegKey::predef(HKEY_CURRENT_USER);
        let _ = hkcu.delete_subkey_all(UNINSTALL_KEY);
    }

    // Programmdaten des Nutzers (Einstellungen)
    log("Entferne Einstellungen", true);
    let _ = std::fs::remove_dir_all(appdata().join(APP_NAME));

    log("Entferne Programmdateien", true);
    // Eigenen Prozess nicht selbst loeschen koennen -> per cmd nach Beenden aufraeumen
    let dir_s = dir.to_string_lossy().to_string();
    let _ = std::process::Command::new("cmd")
        .args([
            "/C",
            "ping",
            "127.0.0.1",
            "-n",
            "2",
            ">NUL",
            "&",
            "del",
            "/f",
            "/q",
            &format!("{dir_s}\\{APP_EXE}"),
            "&",
            "del",
            "/f",
            "/q",
            &format!("{dir_s}\\{UNINST_EXE}"),
            "&",
            "rd",
            "/q",
            &dir_s,
        ])
        .spawn();

    log("Deinstallation abgeschlossen", true);
    Ok(())
}

// ---------------------------------------------------------------------------
// GUI
// ---------------------------------------------------------------------------

use egui::Color32;

const BASE: Color32 = Color32::from_rgb(0x06, 0x09, 0x12);
const CARD: Color32 = Color32::from_rgb(0x12, 0x1A, 0x2D);
const BORDER: Color32 = Color32::from_rgb(0x24, 0x32, 0x4D);
const TEXT: Color32 = Color32::from_rgb(0xF1, 0xF5, 0xFD);
const TEXT2: Color32 = Color32::from_rgb(0x9E, 0xB0, 0xCC);
const MUTED: Color32 = Color32::from_rgb(0x63, 0x76, 0x96);
const ACCENT: Color32 = Color32::from_rgb(0x1E, 0xE3, 0xCF);

#[derive(PartialEq)]
enum Page {
    Welcome,
    Progress,
    Done,
}

struct SetupApp {
    page: Page,
    opts: Options,
    log: Vec<String>,
    result: Option<Result<(), String>>,
    uninstall_mode: bool,
    installed_dir: Option<PathBuf>,
}

impl SetupApp {
    fn new(uninstall_mode: bool) -> Self {
        Self {
            page: Page::Welcome,
            opts: Options {
                dir: default_install_dir(),
                desktop_shortcut: true,
                startmenu_shortcut: true,
                launch_after: true,
            },
            log: Vec::new(),
            result: None,
            uninstall_mode,
            installed_dir: None,
        }
    }
}

fn install_fonts(ctx: &egui::Context) {
    let mut fonts = egui::FontDefinitions::default();
    let system: [(&str, &str); 3] = [
        ("segoeui", "C:/Windows/Fonts/segoeui.ttf"),
        ("seguisym", "C:/Windows/Fonts/seguisym.ttf"),
        ("seguiemj", "C:/Windows/Fonts/seguiemj.ttf"),
    ];
    let mut loaded: Vec<&str> = Vec::new();
    for (name, path) in system {
        if let Ok(bytes) = std::fs::read(path) {
            fonts.font_data.insert(
                name.to_owned(),
                std::sync::Arc::new(egui::FontData::from_owned(bytes)),
            );
            loaded.push(name);
        }
    }
    let prop = fonts
        .families
        .entry(egui::FontFamily::Proportional)
        .or_default();
    let mut new_prop: Vec<String> = Vec::new();
    if loaded.contains(&"segoeui") {
        new_prop.push("segoeui".to_owned());
    }
    new_prop.extend(prop.iter().cloned());
    for fb in ["seguisym", "seguiemj"] {
        if loaded.contains(&fb) {
            new_prop.push(fb.to_owned());
        }
    }
    *prop = new_prop;
    ctx.set_fonts(fonts);
}

fn style(ctx: &egui::Context) {
    install_fonts(ctx);
    ctx.all_styles_mut(|s| {
        s.visuals = egui::Visuals::dark();
        s.visuals.panel_fill = BASE;
        s.visuals.window_fill = BASE;
        s.visuals.extreme_bg_color = CARD;
        s.visuals.faint_bg_color = CARD;
        s.visuals.override_text_color = Some(TEXT);
        s.visuals.widgets.inactive.bg_fill = CARD;
        s.visuals.widgets.hovered.bg_fill = Color32::from_rgb(0x18, 0x23, 0x3B);
        s.visuals.widgets.active.bg_fill = Color32::from_rgb(0x18, 0x23, 0x3B);
        s.visuals.widgets.inactive.bg_stroke = egui::Stroke::new(1.0, BORDER);
        s.visuals.selection.bg_fill = ACCENT.gamma_multiply(0.3);
        s.spacing.item_spacing = egui::vec2(8.0, 8.0);
        s.spacing.button_padding = egui::vec2(12.0, 7.0);
    });
    ctx.set_theme(egui::ThemePreference::Dark);
}

impl eframe::App for SetupApp {
    fn ui(&mut self, ui: &mut egui::Ui, _f: &mut eframe::Frame) {
        let ctx = ui.ctx().clone();
        ctx.request_repaint();
        egui::CentralPanel::default()
            .frame(
                egui::Frame::default()
                    .fill(BASE)
                    .inner_margin(egui::Margin::same(22)),
            )
            .show(ui, |ui| {
                // Kopf
                ui.horizontal(|ui| {
                    ui.label(egui::RichText::new("\u{25C6}").color(ACCENT).size(24.0));
                    ui.vertical(|ui| {
                        ui.label(
                            egui::RichText::new(if self.uninstall_mode {
                                "NeuroWave Studio - Deinstallation"
                            } else {
                                "NeuroWave Studio - Setup"
                            })
                            .strong()
                            .size(19.0),
                        );
                        ui.label(
                            egui::RichText::new(format!("Version {VERSION} - Windows Edition"))
                                .size(11.0)
                                .color(MUTED),
                        );
                    });
                });
                ui.separator();
                ui.add_space(6.0);

                match self.page {
                    Page::Welcome => self.welcome(ui),
                    Page::Progress => self.progress(ui),
                    Page::Done => self.done(ui, &ctx),
                }
            });
    }
}

impl SetupApp {
    fn welcome(&mut self, ui: &mut egui::Ui) {
        if self.uninstall_mode {
            ui.label(egui::RichText::new("NeuroWave Studio entfernen").strong().size(15.0));
            ui.label(
                egui::RichText::new(
                    "Das Programm, alle Verknuepfungen, der Eintrag in \u{201E}Apps & Features\u{201C} \
                     sowie die gespeicherten Einstellungen werden entfernt.",
                )
                .size(12.0)
                .color(TEXT2),
            );
            ui.add_space(14.0);
            if ui
                .add(
                    egui::Button::new(
                        egui::RichText::new("Jetzt entfernen").strong().color(Color32::BLACK),
                    )
                    .fill(Color32::from_rgb(0xFF, 0x57, 0x77)),
                )
                .clicked()
            {
                self.page = Page::Progress;
            }
            if ui.button("Abbrechen").clicked() {
                std::process::exit(0);
            }
            return;
        }

        ui.label(egui::RichText::new("Willkommen beim Setup-Assistenten").strong().size(15.0));
        ui.label(
            egui::RichText::new(
                "Dieser Assistent installiert NeuroWave Studio - den Praezisions-Generator fuer \
                 binaurale, isochrone und monaurale Gehirnwellen - auf Ihrem Computer.",
            )
            .size(12.0)
            .color(TEXT2),
        );
        ui.add_space(10.0);

        egui::Frame::default()
            .fill(CARD)
            .stroke(egui::Stroke::new(1.0, BORDER))
            .inner_margin(egui::Margin::same(12))
            .corner_radius(egui::CornerRadius::same(10))
            .show(ui, |ui| {
                ui.label(egui::RichText::new("ZIELORDNER").size(10.0).color(MUTED));
                let mut s = self.opts.dir.to_string_lossy().to_string();
                if ui.add(egui::TextEdit::singleline(&mut s).desired_width(f32::INFINITY)).changed() {
                    self.opts.dir = PathBuf::from(s);
                }
                ui.add_space(4.0);
                ui.checkbox(&mut self.opts.startmenu_shortcut, "Startmenue-Verknuepfung erstellen");
                ui.checkbox(&mut self.opts.desktop_shortcut, "Desktop-Verknuepfung erstellen");
                ui.checkbox(&mut self.opts.launch_after, "NeuroWave Studio nach der Installation starten");
                ui.add_space(4.0);
                ui.label(
                    egui::RichText::new(
                        "Es werden keine Administratorrechte benoetigt - die Installation erfolgt \
                         im Benutzerprofil.",
                    )
                    .size(10.5)
                    .color(MUTED),
                );
            });

        ui.add_space(12.0);
        ui.horizontal(|ui| {
            if ui
                .add(
                    egui::Button::new(
                        egui::RichText::new("Installieren").strong().color(Color32::BLACK),
                    )
                    .fill(ACCENT),
                )
                .clicked()
            {
                self.page = Page::Progress;
            }
            if ui.button("Abbrechen").clicked() {
                std::process::exit(0);
            }
        });
    }

    fn progress(&mut self, ui: &mut egui::Ui) {
        if self.result.is_none() {
            let mut lines: Vec<String> = Vec::new();
            self.result = Some(if self.uninstall_mode {
                uninstall(|msg, _ok| lines.push(msg.to_string()))
            } else {
                install(&self.opts, |msg, _ok| lines.push(msg.to_string()))
            });
            self.log = lines;
            self.page = Page::Done;
        }
        ui.spinner();
        ui.label(egui::RichText::new("Bitte warten ...").size(12.0).color(TEXT2));
    }

    fn done(&mut self, ui: &mut egui::Ui, ctx: &egui::Context) {
        let ok = matches!(self.result, Some(Ok(())));
        ui.label(
            egui::RichText::new(if ok {
                if self.uninstall_mode {
                    "Deinstallation abgeschlossen"
                } else {
                    "Installation abgeschlossen"
                }
            } else {
                "Es ist ein Fehler aufgetreten"
            })
            .strong()
            .size(15.0)
            .color(if ok { ACCENT } else { Color32::from_rgb(0xFF, 0x57, 0x77) }),
        );

        egui::ScrollArea::vertical()
            .max_height(190.0)
            .auto_shrink([false, false])
            .show(ui, |ui| {
                for l in &self.log {
                    ui.label(egui::RichText::new(format!("\u{2022} {l}")).size(11.0).color(TEXT2));
                }
                if let Some(Err(e)) = &self.result {
                    ui.label(
                        egui::RichText::new(format!("Fehler: {e}"))
                            .size(11.0)
                            .color(Color32::from_rgb(0xFF, 0x57, 0x77)),
                    );
                }
            });

        ui.add_space(10.0);
        ui.horizontal(|ui| {
            if !self.uninstall_mode && ok {
                if ui
                    .add(egui::Button::new(
                        egui::RichText::new("NeuroWave Studio starten").strong().color(Color32::BLACK),
                    )
                    .fill(ACCENT))
                    .clicked()
                {
                    let exe = self.opts.dir.join(APP_EXE);
                    let _ = std::process::Command::new(exe).spawn();
                    ctx.send_viewport_cmd(egui::ViewportCommand::Close);
                }
            }
            if ui.button("Schliessen").clicked() {
                ctx.send_viewport_cmd(egui::ViewportCommand::Close);
            }
        });
    }
}

// ---------------------------------------------------------------------------
// Einstieg
// ---------------------------------------------------------------------------

fn main() -> eframe::Result<()> {
    let args: Vec<String> = std::env::args().collect();
    let silent = args.iter().any(|a| a == "--silent" || a == "/S");
    let uninstall_mode = args.iter().any(|a| a == "--uninstall" || a == "/U");

    if silent {
        let res = if uninstall_mode {
            uninstall(|_, _| {})
        } else {
            install(&default_install_dir_options(), |_, _| {})
        };
        std::process::exit(if res.is_ok() { 0 } else { 1 });
    }

    let options = eframe::NativeOptions {
        viewport: egui::ViewportBuilder::default()
            .with_inner_size([620.0, 470.0])
            .with_resizable(false)
            .with_title(if uninstall_mode {
                "NeuroWave Studio deinstallieren"
            } else {
                "NeuroWave Studio Setup"
            }),
        ..Default::default()
    };

    eframe::run_native(
        "NeuroWave Studio Setup",
        options,
        Box::new(move |cc| {
            style(&cc.egui_ctx);
            Ok(Box::new(SetupApp::new(uninstall_mode)))
        }),
    )
}

fn default_install_dir_options() -> Options {
    Options {
        dir: default_install_dir(),
        desktop_shortcut: true,
        startmenu_shortcut: true,
        launch_after: false,
    }
}
