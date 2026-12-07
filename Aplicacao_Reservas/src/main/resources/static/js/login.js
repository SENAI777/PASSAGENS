const campoUsuario = document.getElementById('usuario');

if (campoUsuario) {
    campoUsuario.addEventListener('input', () => {
        if (/^\d/.test(campoUsuario.value)) {
            campoUsuario.value = campoUsuario.value
                .replace(/\D/g, '')
                .replace(/(\d{3})(\d)/, '$1.$2')
                .replace(/(\d{3})(\d)/, '$1.$2')
                .replace(/(\d{3})(\d{1,2})$/, '$1-$2')
                .slice(0, 14);
        }
    });
}
