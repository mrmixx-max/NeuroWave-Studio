fn main() {
    #[cfg(windows)]
    {
        let mut res = winresource::WindowsResource::new();
        res.set("ProductName", "NeuroWave Studio");
        res.set("FileDescription", "NeuroWave Studio - Gehirnwellen-Generator");
        res.set("CompanyName", "NeuroWave Studio");
        res.set("LegalCopyright", "MIT License");
        // Versionsinfo folgt der Cargo-Version ([workspace.package] in Cargo.toml) - eine Quelle.
        let win_version = format!("{}.0", std::env::var("CARGO_PKG_VERSION").unwrap_or_else(|_| "0.0.0".into()));
        res.set("ProductVersion", &win_version);
        res.set("FileVersion", &win_version);
        let ico = std::path::Path::new(env!("CARGO_MANIFEST_DIR")).join("assets/neurowave.ico");
        if ico.exists() {
            res.set_icon(ico.to_str().unwrap());
        }
        if let Err(e) = res.compile() {
            println!("cargo:warning=winresource failed: {e}");
        }
    }
}
