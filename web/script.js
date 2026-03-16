// Global state
let serverRunning = false;
let refreshInterval = null;

// Initialize on page load
document.addEventListener('DOMContentLoaded', () => {
    // Get network info
    fetchNetworkInfo();

    // Load file list
    refreshFileList();

    // Set up file upload
    setupFileUpload();

    // Set up button handlers
    document.getElementById('startServerBtn').addEventListener('click', startServer);
    document.getElementById('stopServerBtn').addEventListener('click', stopServer);

    // Auto-refresh file list every 5 seconds
    refreshInterval = setInterval(refreshFileList, 5000);
});

// Clean up on page unload
window.addEventListener('beforeunload', () => {
    if (refreshInterval) {
        clearInterval(refreshInterval);
    }
});

// Fetch network information
async function fetchNetworkInfo() {
    try {
        // This would need a separate API endpoint
        // For now, just show a message
        document.getElementById('ipAddress').textContent = 'Ready to start';
    } catch (error) {
        console.error('Failed to get network info:', error);
    }
}

// Start server
async function startServer() {
    try {
        const startBtn = document.getElementById('startServerBtn');
        const stopBtn = document.getElementById('stopServerBtn');
        const qrSection = document.getElementById('qrSection');

        startBtn.disabled = true;
        startBtn.textContent = 'Starting...';

        const response = await fetch('/api/start');
        const data = await response.json();

        if (data.success) {
            serverRunning = true;

            // Show QR code
            document.getElementById('qrImage').src = data.qrDataUrl;
            document.getElementById('serverUrl').textContent = data.url;
            document.getElementById('ipAddress').textContent = 'Running at ' + data.url;
            qrSection.classList.remove('hidden');

            // Update buttons
            startBtn.disabled = true;
            stopBtn.disabled = false;

            showNotification('Server started successfully!', 'success');
        }
    } catch (error) {
        console.error('Failed to start server:', error);
        showNotification('Failed to start server', 'error');
    } finally {
        document.getElementById('startServerBtn').disabled = serverRunning;
        document.getElementById('startServerBtn').innerHTML = '<span class="btn-icon">🚀</span> START SERVER';
    }
}

// Stop server
async function stopServer() {
    try {
        const stopBtn = document.getElementById('stopServerBtn');
        const startBtn = document.getElementById('startServerBtn');
        const qrSection = document.getElementById('qrSection');

        stopBtn.disabled = true;
        stopBtn.textContent = 'Stopping...';

        const response = await fetch('/api/stop');
        const data = await response.json();

        if (data.success) {
            serverRunning = false;
            document.getElementById('ipAddress').textContent = 'Ready to start';

            // Hide QR code
            qrSection.classList.add('hidden');

            // Update buttons
            startBtn.disabled = false;
            stopBtn.disabled = true;

            showNotification('Server stopped', 'info');
        }
    } catch (error) {
        console.error('Failed to stop server:', error);
        showNotification('Failed to stop server', 'error');
    } finally {
        document.getElementById('stopServerBtn').disabled = !serverRunning;
        document.getElementById('stopServerBtn').innerHTML = '<span class="btn-icon">🛑</span> STOP SERVER';
    }
}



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
                        <button class="btn btn-danger btn-sm" onclick="deleteFile('${escapeHtml(file.name)}')">
                            <span class="btn-icon">🗑️</span> Remove
                        </button>
                    </div>
                </div>
            `;
        });

        fileList.innerHTML = html;
    } catch (error) {
        console.error('Failed to refresh file list:', error);
    }
}

// Set up file upload
function setupFileUpload() {
    const fileInput = document.getElementById('fileUpload');

    fileInput.addEventListener('change', async (event) => {
        const files = event.target.files;
        if (files.length === 0) return;

        let successCount = 0;
        let failCount = 0;

        showNotification(`Uploading ${files.length} file(s)...`, 'info');

        for (let i = 0; i < files.length; i++) {
            const file = files[i];
            try {
                const response = await fetch('/api/upload', {
                    method: 'POST',
                    headers: {
                        'X-File-Name': encodeURIComponent(file.name)
                    },
                    body: file
                });

                const data = await response.json();
                if (data.success) {
                    successCount++;
                } else {
                    failCount++;
                    console.error(`Failed to upload ${file.name}: ${data.message}`);
                }
            } catch (error) {
                failCount++;
                console.error(`Error uploading ${file.name}:`, error);
            }
        }

        if (failCount === 0) {
            showNotification(`Successfully uploaded ${successCount} file(s)`, 'success');
        } else {
            showNotification(`Uploaded ${successCount} file(s). Failed to upload ${failCount} file(s).`, 'warning');
        }

        // Refresh file list
        refreshFileList();

        // Clear input
        fileInput.value = '';
    });
}

// Copy URL to clipboard
function copyUrl() {
    const url = document.getElementById('serverUrl').textContent;
    navigator.clipboard.writeText(url).then(() => {
        showNotification('URL copied to clipboard!', 'success');
    }).catch(() => {
        showNotification('Failed to copy URL', 'error');
    });
}

// Show notification (simple alert for now, can be enhanced)
function showNotification(message, type, duration = 3000) {
    // You can replace this with a fancy toast notification
    console.log(`[${type}] ${message}`);

    // Simple console colors
    const styles = {
        success: 'color: green; font-weight: bold',
        error: 'color: red; font-weight: bold',
        info: 'color: blue; font-weight: bold',
        warning: 'color: orange; font-weight: bold'
    };

    console.log(`%c${message}`, styles[type] || '');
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

// Delete file
async function deleteFile(fileName) {
    if (!confirm(`Are you sure you want to remove ${fileName}?`)) {
        return;
    }

    try {
        const response = await fetch(`/api/delete/${encodeURIComponent(fileName)}`, {
            method: 'DELETE'
        });

        const data = await response.json();

        if (data.success) {
            showNotification(`Removed ${fileName}`, 'success');
            refreshFileList();
        } else {
            showNotification(`Failed to remove ${fileName}: ${data.message}`, 'error');
        }
    } catch (error) {
        console.error(`Error deleting ${fileName}:`, error);
        showNotification(`Error removing ${fileName}`, 'error');
    }
}