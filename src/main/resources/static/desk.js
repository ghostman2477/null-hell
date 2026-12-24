// Keep source as text, including in the preview. No submitted Java is evaluated.
function colorize(node, source) {
    node.replaceChildren();
    const pieces = source.split(/("\w[^"]*"|\b(?:public|class|private|return|new|import|void|null)\b|@Service|\b(?:String|Optional|Mailer|List|Objects)\b)/g);
    for (const [index, part] of pieces.entries()) {
        if (index % 2 === 0) node.append(part);
        else {
            const token = document.createElement('span');
            token.className = part.startsWith('"') ? 'string' : /^[A-Z@]/.test(part) ? 'type' : 'keyword';
            token.textContent = part;
            node.append(token);
        }
    }
}

document.querySelectorAll('.source code').forEach(node => colorize(node, node.textContent));
const form = document.querySelector('.actions form');
if (form) {
    const target = document.querySelector('.bug code');
    const original = target.textContent;
    function preview() {
        const selection = form.querySelector('input:checked');
        const replacement = selection?.closest('label').querySelector('code').textContent;
        const indent = original.match(/^\s*/)[0];
        colorize(target, selection ? indent + replacement : original);
        target.parentElement.classList.toggle('preview', !!selection);
        document.querySelector('#mode').textContent = selection ? 'Preview' : 'Source';
        form.querySelector('button').disabled = !selection;
    }
    form.addEventListener('change', preview);
    window.addEventListener('pageshow', preview);
    preview();
}
