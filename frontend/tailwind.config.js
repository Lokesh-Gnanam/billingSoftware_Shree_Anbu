/** @type {import('tailwindcss').Config} */
export default {
  content: [
    "./index.html",
    "./src/**/*.{js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      fontFamily: {
        sans: ['"DM Sans"', '"Meera Inimai"', '-apple-system', 'BlinkMacSystemFont', '"Segoe UI"', 'Roboto', '"Helvetica Neue"', 'Arial', 'sans-serif'],
        body: ['"DM Sans"', '"Meera Inimai"', '-apple-system', 'BlinkMacSystemFont', '"Segoe UI"', 'Roboto', '"Helvetica Neue"', 'Arial', 'sans-serif'],
        title: ['"DM Sans"', '"Meera Inimai"', '-apple-system', 'BlinkMacSystemFont', '"Segoe UI"', 'Roboto', 'sans-serif'],
      },
      colors: {
        brand: {
          bg: '#FFFFFF',
          primary: '#9368B7',
          'primary-hover': '#7A519E',
          indigo: '#231651',
          umber: '#593D3B',
          mint: '#D6FFF6',
          gold: '#E9C46A',
          accent: '#D6FFF6',
          text: '#231651',
          secondary: '#593D3B',
          'text-secondary': '#593D3B',
          surface: '#F7F4FB',
          border: '#E4DAEF',
          white: '#FFFFFF',
        }
      },
      boxShadow: {
        'soft': '0 2px 10px -2px rgba(35, 22, 81, 0.06), 0 4px 16px -4px rgba(35, 22, 81, 0.08)',
        'card': '0 1px 3px 0 rgba(35, 22, 81, 0.05), 0 1px 2px -1px rgba(35, 22, 81, 0.05)',
      }
    },
  },
  plugins: [],
}
