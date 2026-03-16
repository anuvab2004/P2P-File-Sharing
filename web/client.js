// Global state
let refreshInterval = null;

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    // Load file list
    refreshFileList();

    // Auto-refresh file list every 5 seconds
    refreshInterval = setInterval(refreshFileList, 5000);
});

// Clean up on page unload
window.addEventListener('beforeunload', () => {
    if (refreshInterval) {
        clearInterval(refreshInterval);
    }
});

// Refresh file list
async function refreshFileList() {
    try {
        const response = await fetch('/api/files');
        const files = await response.json();

        const fileList = document.getElementById('fileList');

        if (files.length === 0) {
            fileList.innerHTML = '<div class="loading">📂 No files shared yet</div>';
            return;
        }

        let html = '';
        files.forEach(file => {
            const encodedFileName = encodeURIComponent(file.name);
            html += `
                <div class="file-item">
                    <span class="file-name">📄 ${escapeHtml(file.name)}</span>
                    <div class="file-meta">
                        <span class="file-size">${file.sizeFormatted}</span>
                        <a href="/download?file=${encodedFileName}" class="btn btn-download" download="${escapeHtml(file.name)}" onclick="showDownloadStarted('${escapeHtml(file.name)}')">
                            <span class="btn-icon">⬇️</span> Download
                        </a>
                    </div>
                </div>
            `;
        });

        fileList.innerHTML = html;
    } catch (error) {
        console.error('Failed to refresh file list:', error);
    }
}

// Escape HTML special characters
function escapeHtml(unsafe) {
    return unsafe
        .replace(/&/g, "&amp;")
        .replace(/</g, "&lt;")
        .replace(/>/g, "&gt;")
        .replace(/"/g, "&quot;")
        .replace(/'/g, "&#039;");
}

let toastTimeout = null;

// Show a notification that a download has started
function showDownloadStarted(fileName) {
    const container = document.getElementById('notification-container');
    if (!container) return;

    // Clear previous if exists
    if (toastTimeout) {
        clearTimeout(toastTimeout);
    }

    container.innerHTML = `
        <div class="toast">
            <span class="toast-icon">📩</span>
            <div class="toast-content">
                <strong>Download Started</strong>
                <p>${fileName} is downloading in the background. Check your recent files.</p>
            </div>
        </div>
    `;

    container.classList.add('show');

    // Auto hide after 5 seconds
    toastTimeout = setTimeout(() => {
        container.classList.remove('show');
    }, 5000);
}
