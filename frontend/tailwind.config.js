module.exports = {
  content: ["./index.html", "./src/**/*.{vue,js,ts,jsx,tsx}"],
  theme: {
    extend: {
      colors: {
        primary: '#b8ff2c',
        'primary-active': '#a2eb18',
        accent: '#d7ff72',
        canvas: '#0b0d0f',
        'surface-dark': '#121518',
        'surface-elevated': '#1a1f24',
        'surface-soft': '#20262c',
        hairline: '#2d343c',
        'on-dark': '#ffffff',
        'on-dark-soft': '#b8c0c7',
        'on-primary': '#111111',
      },
      borderRadius: {
        'xs': '6px',
        'sm': '10px',
        'md': '14px',
        'lg': '20px',
        'xl': '28px',
      },
      boxShadow: {
        'soft': '0 4px 12px rgba(0,0,0,0.18)',
        'elevated': '0 12px 32px rgba(0,0,0,0.28)',
        'glow': '0 0 20px rgba(184,255,44,0.35)',
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', 'sans-serif'],
      },
    },
  },
  plugins: [],
}