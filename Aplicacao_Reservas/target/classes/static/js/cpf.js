function aplicarMascaraCpf(cpf) {
    return cpf
        .replace(/\D/g, '')
        .replace(/(\d{3})(\d)/, '$1.$2')
        .replace(/(\d{3})(\d)/, '$1.$2')
        .replace(/(\d{3})(\d{1,2})$/, '$1-$2')
        .slice(0, 14);
}

const campoCpf = document.getElementById('cpf');

if (campoCpf) {
    campoCpf.addEventListener('input', () => {
        campoCpf.value = aplicarMascaraCpf(campoCpf.value);
    });
    campoCpf.value = aplicarMascaraCpf(campoCpf.value);
}
