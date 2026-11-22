const API_BASE_URL = "http://localhost:8080/rest/api";

const MODES = {
    "pdf-to-word": {
        title: "PDF to Word",
        desc: "Convert a PDF document into an editable .docx file.",
        hint: "Supported: .pdf (Max 200MB)",
        btnText: "Convert to Word",
        accept: ".pdf",
        multiple: false,
        fieldName: "file",
        endpoint: "/convert/pdf-to-word",
        defaultFilename: "converted.docx"
    },
    "word-to-pdf": {
        title: "Word to PDF",
        desc: "Convert a Word (.docx) document into a standard PDF file.",
        hint: "Supported: .docx (Max 200MB)",
        btnText: "Convert to PDF",
        accept: ".docx",
        multiple: false,
        fieldName: "file",
        endpoint: "/convert/word-to-pdf",
        defaultFilename: "converted.pdf"
    },
    "compress": {
        title: "Compress PDF",
        desc: "Reduce PDF file size while preserving readability.",
        hint: "Supported: .pdf (Max 200MB)",
        btnText: "Compress PDF",
        accept: ".pdf",
        multiple: false,
        fieldName: "file",
        endpoint: "/pdf/compress",
        defaultFilename: "compressed.pdf"
    },
    "merge": {
        title: "Merge PDFs",
        desc: "Combine 2 to 10 PDF files into a single document.",
        hint: "Supported: .pdf (Min 2, Max 10 files)",
        btnText: "Merge PDFs",
        accept: ".pdf",
        multiple: true,
        fieldName: "files",
        endpoint: "/pdf/merge",
        defaultFilename: "merged.pdf"
    }
};

let currentMode = "pdf-to-word";
let selectedFiles = [];

const tabBtns = document.querySelectorAll(".tab-btn");
const modeTitle = document.getElementById("mode-title");
const modeDesc = document.getElementById("mode-desc");
const fileHint = document.getElementById("file-hint");
const dropZone = document.getElementById("drop-zone");
const fileInput = document.getElementById("file-input");
const fileList = document.getElementById("file-list");
const alertBox = document.getElementById("alert-box");
const submitBtn = document.getElementById("submit-btn");

// Tab switch
tabBtns.forEach(btn => {
    btn.addEventListener("click", () => {
        tabBtns.forEach(b => b.classList.remove("active"));
        btn.classList.add("active");
        switchMode(btn.dataset.mode);
    });
});

function switchMode(mode) {
    currentMode = mode;
    selectedFiles = [];
    const config = MODES[mode];

    modeTitle.textContent = config.title;
    modeDesc.textContent = config.desc;
    fileHint.textContent = config.hint;
    submitBtn.textContent = config.btnText;
    fileInput.accept = config.accept;
    fileInput.multiple = config.multiple;

    hideAlert();
    renderFileList();
}

// Document selection and Drag & Drop
dropZone.addEventListener("click", () => fileInput.click());

dropZone.addEventListener("dragover", (e) => {
    e.preventDefault();
    dropZone.classList.add("dragover");
});

dropZone.addEventListener("dragleave", () => dropZone.classList.remove("dragover"));

dropZone.addEventListener("drop", (e) => {
    e.preventDefault();
    dropZone.classList.remove("dragover");
    handleFiles(e.dataTransfer.files);
});

fileInput.addEventListener("change", (e) => {
    handleFiles(e.target.files);
    fileInput.value = "";
});

function handleFiles(files) {
    hideAlert();
    const incoming = Array.from(files);
    if (incoming.length === 0) return;

    if (MODES[currentMode].multiple) {
        selectedFiles = [...selectedFiles, ...incoming];
    } else {
        selectedFiles = [incoming[0]];
    }
    renderFileList();
}

function renderFileList() {
    fileList.innerHTML = "";
    selectedFiles.forEach((file, index) => {
        const li = document.createElement("li");
        li.className = "file-item";
        const sizeMB = (file.size / (1024 * 1024)).toFixed(2);
        li.innerHTML = `
            <span>${file.name} <small style="color:#64748b">(${sizeMB} MB)</small></span>
            <button class="remove-file" onclick="removeFile(${index})">✕</button>
        `;
        fileList.appendChild(li);
    });

    const isMerge = MODES[currentMode].multiple;
    submitBtn.disabled = isMerge ? selectedFiles.length < 2 : selectedFiles.length === 0;
}

window.removeFile = function(index) {
    selectedFiles.splice(index, 1);
    hideAlert();
    renderFileList();
};

// API request and download
submitBtn.addEventListener("click", async () => {
    const config = MODES[currentMode];
    const formData = new FormData();

    if (config.multiple) {
        selectedFiles.forEach(file => formData.append(config.fieldName, file));
    } else {
        formData.append(config.fieldName, selectedFiles[0]);
    }

    setLoading(true);
    hideAlert();

    try {
        const response = await fetch(`${API_BASE_URL}${config.endpoint}`, {
            method: "POST",
            body: formData
        });

        if (!response.ok) {
            const errorData = await response.json().catch(() => null);
            const errorMsg = errorData?.exception?.message || errorData?.message || "An unexpected error occurred.";
            throw new Error(errorMsg);
        }


        const disposition = response.headers.get("Content-Disposition");
        let filename = config.defaultFilename;
        if (disposition && disposition.includes("filename=")) {
            filename = disposition.split("filename=")[1].replace(/["']/g, "").trim();
        }

        // Download the file on browser
        const blob = await response.blob();
        const downloadUrl = URL.createObjectURL(blob);
        const a = document.createElement("a");
        a.href = downloadUrl;
        a.download = filename;
        document.body.appendChild(a);
        a.click();
        a.remove();
        URL.revokeObjectURL(downloadUrl);

        showAlert("Success! Your file has been downloaded.", "success");
    } catch (err) {
        showAlert(err.message, "error");
    } finally {
        setLoading(false);
    }
});

function setLoading(isLoading) {
    submitBtn.disabled = isLoading;
    submitBtn.textContent = isLoading ? "Processing..." : MODES[currentMode].btnText;
}

function showAlert(message, type) {
    alertBox.textContent = message;
    alertBox.className = `alert ${type}`;
}

function hideAlert() {
    alertBox.className = "alert hidden";
}