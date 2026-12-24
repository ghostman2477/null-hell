const motion = matchMedia('(prefers-reduced-motion: reduce)');
const rain = document.querySelector('.rain');
if (!motion.matches) {
    for (let n = 0; n < 75; n++) {
        const drop = document.createElement('i');
        drop.style.left = Math.random() * 100 + '%';
        drop.style.animationDuration = (0.55 + Math.random() * 0.7) + 's';
        drop.style.animationDelay = -Math.random() * 2 + 's';
        drop.style.opacity = Math.random() * 0.72;
        rain.append(drop);
    }
}

document.querySelector('.instructions').onclick = () => document.querySelector('dialog').showModal();

// A loop of filtered noise for rain. Audio is opt-in and limited to the room.
const sound = document.querySelector('#sound');
let audio;
sound.onclick = async () => {
    if (!audio) {
        audio = new AudioContext();
        const buffer = audio.createBuffer(1, audio.sampleRate * 5, audio.sampleRate);
        const samples = buffer.getChannelData(0);
        for (let i = 0; i < samples.length; i++) samples[i] = Math.random() * 2 - 1;
        const noise = audio.createBufferSource();
        noise.buffer = buffer;
        noise.loop = true;
        const filter = audio.createBiquadFilter();
        filter.type = 'lowpass';
        filter.frequency.value = 1450;
        const gain = audio.createGain();
        gain.gain.value = 0.1;
        noise.connect(filter).connect(gain).connect(audio.destination);
        noise.start();
    }
    const enabled = sound.getAttribute('aria-pressed') !== 'true';
    if (enabled) await audio.resume();
    else await audio.suspend();
    sound.setAttribute('aria-pressed', String(enabled));
    sound.querySelector('span').textContent = enabled ? 'Rain on' : 'Rain off';
};

document.querySelectorAll('.power, .hotspot').forEach(link => {
    link.onclick = event => {
        if (event.ctrlKey || event.metaKey || event.shiftKey || motion.matches) return;
        event.preventDefault();
        if (document.body.classList.contains('starting')) return;
        document.body.classList.add('starting');
        setTimeout(() => location.assign(link.href), 2200);
    };
});
window.addEventListener('pageshow', () => document.body.classList.remove('starting'));
