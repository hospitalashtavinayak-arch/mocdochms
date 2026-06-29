/** @type {import('tailwindcss').Config} */
module.exports = {
  content: [
    './src/main/resources/templates/**/*.html',
    './src/main/java/**/*.java'
  ],
  theme: {
    extend: {
      colors: {
        hms: {
          ink: '#172033',
          muted: '#607089',
          teal: '#0f766e',
          navy: '#111827'
        }
      },
      borderRadius: {
        hms: '8px'
      }
    }
  }
};
