fn main() {
    #[cfg(windows)]
    {
        let mut res = winresource::WindowsResource::new();
        res.set("ProductName", "NeuroWave Studio Setup");
        res.set("FileDescription", "NeuroWave Studio - Installationsprogramm");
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
        // Administratorrechte anfordern (maschinenweite Installation moeglich)
        res.set_manifest(
            r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<assembly xmlns="urn:schemas-microsoft-com:asm.v1" manifestVersion="1.0">
  <trustInfo xmlns="urn:schemas-microsoft-com:asm.v3">
    <security><requestedPrivileges>
      <requestedExecutionLevel level="asInvoker" uiAccess="false"/>
    </requestedPrivileges></security>
  </trustInfo>
  <compatibility xmlns="urn:schemas-microsoft-com:compatibility.v1">
    <application>
      <supportedOS Id="{8e0f7a12-bfb3-4fe8-b9a5-48fd50a15a9a}"/>
    </application>
  </compatibility>
</assembly>"#,
        );
        if let Err(e) = res.compile() {
            println!("cargo:warning=winresource failed: {e}");
        }
    }
}
