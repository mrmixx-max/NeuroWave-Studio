fn main() {
    #[cfg(windows)]
    {
        let mut res = winresource::WindowsResource::new();
        res.set("ProductName", "NeuroWave Studio");
        res.set("FileDescription", "NeuroWave Studio - Gehirnwellen-Generator");
        res.set("CompanyName", "NeuroWave Studio");
        res.set("LegalCopyright", "MIT License");
        res.set("ProductVersion", "1.0.0.0");
        res.set("FileVersion", "1.0.0.0");
        let ico = std::path::Path::new(env!("CARGO_MANIFEST_DIR")).join("assets/neurowave.ico");
        if ico.exists() {
            res.set_icon(ico.to_str().unwrap());
        }
        if let Err(e) = res.compile() {
            println!("cargo:warning=winresource failed: {e}");
        }
    }
}
