/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      colors: {
        brand: {
          bg: '#FFFFFF',
          accent: '#99E195',
          primary: '#3C7C4C',
          'primary-hover': '#2F633C',
          text: '#23452D',
          'text-secondary': '#66756A',
          surface: '#F3FAF2',
          border: '#DCEBDD',
          white: '#FFFFFF',
        }
      },
      boxShadow: {
        'soft': '0 2px 10px -2px rgba(35, 69, 45, 0.06), 0 4px 16px -4px rgba(35, 69, 45, 0.08)',
        'card': '0 1px 3px 0 rgba(35, 69, 45, 0.05), 0 1px 2px -1px rgba(35, 69, 45, 0.05)',
      }
    },
  },
  plugins: [],
}
