const moduleList = document.querySelector("#content-modules");
const moduleTemplate = document.querySelector("#content-module-template");
const addButtons = document.querySelectorAll("[data-add-module]");

function updateFileUi(module) {
    const fileInput = module.querySelector("[data-image-file]");
    const fileName = module.querySelector("[data-file-name]");
    const preview = module.querySelector("[data-image-preview]");
    const file = fileInput.files[0];

    if (preview.dataset.previewUrl) {
        URL.revokeObjectURL(preview.dataset.previewUrl);
        delete preview.dataset.previewUrl;
    }

    if (!file) {
        fileName.textContent = "선택된 파일 없음";
        preview.removeAttribute("src");
        preview.classList.remove("is-visible");
        return;
    }

    fileName.textContent = file.name;
    const previewUrl = URL.createObjectURL(file);
    preview.dataset.previewUrl = previewUrl;
    preview.src = previewUrl;
    preview.classList.add("is-visible");
}

function bindDropZone(module) {
    const dropZone = module.querySelector("[data-drop-zone]");
    const fileInput = module.querySelector("[data-image-file]");

    if (dropZone.dataset.dropBound === "true") {
        return;
    }

    dropZone.dataset.dropBound = "true";

    ["dragenter", "dragover"].forEach((eventName) => {
        dropZone.addEventListener(eventName, (event) => {
            event.preventDefault();
            dropZone.classList.add("is-dragging");
        });
    });

    ["dragleave", "drop"].forEach((eventName) => {
        dropZone.addEventListener(eventName, (event) => {
            event.preventDefault();
            dropZone.classList.remove("is-dragging");
        });
    });

    dropZone.addEventListener("drop", (event) => {
        const file = event.dataTransfer.files[0];

        if (!file || !file.type.startsWith("image/")) {
            return;
        }

        const transfer = new DataTransfer();
        transfer.items.add(file);
        fileInput.files = transfer.files;
        updateFileUi(module);
    });

    fileInput.addEventListener("change", () => updateFileUi(module));
}

function refreshModules() {
    const modules = moduleList.querySelectorAll("[data-content-module]");

    modules.forEach((module, index) => {
        const typeSelect = module.querySelector("[data-module-type]");
        const valueInput = module.querySelector("[data-module-value]");
        const textField = module.querySelector("[data-text-field]");
        const imageField = module.querySelector("[data-image-field]");
        const fileInput = module.querySelector("[data-image-file]");
        const valueLabel = module.querySelector("[data-module-label]");
        const legend = module.querySelector("legend");
        const removeButton = module.querySelector("[data-remove-module]");
        const typeId = `content-type-${index}`;
        const valueId = `content-value-${index}`;
        const fileId = `content-file-${index}`;
        const isImage = typeSelect.value === "IMAGE";

        legend.textContent = `콘텐츠 ${index + 1}`;
        typeSelect.id = typeId;
        typeSelect.previousElementSibling.htmlFor = typeId;
        valueInput.id = valueId;
        valueLabel.htmlFor = valueId;
        fileInput.id = fileId;
        imageField.querySelector(":scope > label").htmlFor = fileId;
        imageField.querySelector("[data-drop-zone]").htmlFor = fileId;

        textField.classList.toggle("is-hidden", isImage);
        imageField.classList.toggle("is-hidden", !isImage);
        valueInput.required = !isImage;
        fileInput.required = isImage;
        removeButton.disabled = modules.length === 1;

        bindDropZone(module);
    });
}

function addModule(type) {
    const fragment = moduleTemplate.content.cloneNode(true);
    const module = fragment.querySelector("[data-content-module]");
    module.querySelector("[data-module-type]").value = type;
    moduleList.append(fragment);
    refreshModules();

    const addedModule = moduleList.lastElementChild;
    const focusTarget = type === "IMAGE"
        ? addedModule.querySelector("[data-image-file]")
        : addedModule.querySelector("[data-module-value]");
    focusTarget.focus();
}

addButtons.forEach((button) => {
    button.addEventListener("click", () => addModule(button.dataset.addModule));
});

moduleList.addEventListener("change", (event) => {
    if (event.target.matches("[data-module-type]")) {
        refreshModules();
    }
});

moduleList.addEventListener("click", (event) => {
    const removeButton = event.target.closest("[data-remove-module]");

    if (!removeButton) {
        return;
    }

    const module = removeButton.closest("[data-content-module]");
    const preview = module.querySelector("[data-image-preview]");

    if (preview.dataset.previewUrl) {
        URL.revokeObjectURL(preview.dataset.previewUrl);
    }

    module.remove();
    refreshModules();
});

refreshModules();
