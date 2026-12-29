document.addEventListener('DOMContentLoaded', () => {
    const toast = document.createElement('div');
    toast.id = 'toast';
    document.body.appendChild(toast);
    const say = (msg) => {
        toast.textContent = msg;
        toast.classList.add('show');
        setTimeout(() => toast.classList.remove('show'), 2200);
    };

    document.querySelectorAll('form').forEach(f => {
        f.addEventListener('submit', e => {
            const ask = f.dataset.confirm;
            if (ask && !confirm(ask)) { e.preventDefault(); return; }
            setTimeout(() => {
                f.querySelectorAll('button[type=submit],button:not([type]),input[type=submit]').forEach(b => {
                    b.disabled = true;
                    if (b.tagName === 'BUTTON') b.textContent = 'Please wait...';
                });
            }, 0);
        });
    });

    window.addEventListener('pageshow', e => {
        if (e.persisted) location.reload();
    });

    document.querySelectorAll('[data-copy]').forEach(b => {
        b.addEventListener('click', () => {
            let text = b.dataset.copy;
            if (text.startsWith('/')) text = location.origin + text;
            navigator.clipboard.writeText(text)
                .then(() => say('Copied!'))
                .catch(() => say('Could not copy'));
        });
    });

    document.querySelectorAll('input[data-filter]').forEach(inp => {
        const rows = document.querySelectorAll(inp.dataset.filter + ' tbody tr');
        inp.addEventListener('input', () => {
            const q = inp.value.toLowerCase();
            rows.forEach(r => r.style.display = r.textContent.toLowerCase().includes(q) ? '' : 'none');
        });
    });

    document.querySelectorAll('.alert,.success,.error').forEach(a => {
        setTimeout(() => { a.style.opacity = 0; }, 6000);
    });
});