const { resolve } = require('./shared')
/** @type {import('tailwindcss').Config} */
module.exports = {
    content: ["./index.html", "./**/*.vue"].map(resolve),
    theme: {

    },
    plugins: [],
    corePlugins: {
        preflight: false,
        container: false
    },
};
