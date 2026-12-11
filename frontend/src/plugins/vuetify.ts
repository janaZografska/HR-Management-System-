import { createVuetify } from 'vuetify';
import 'vuetify/styles';
import '@mdi/font/css/materialdesignicons.css'
import { VDateInput } from 'vuetify/labs/VDateInput'

export default createVuetify({
   components: {
    VDateInput,
  },
  icons: {
    defaultSet: 'mdi',
  },
  theme: {
    defaultTheme: 'light',

    themes: {
      light: {
        dark: false,
        colors: {
          primary: '#3b9797',
          background: '#FFFFFF',
          surface: '#FFFFFF',
          delete: '#6b7280'
        },
      },

      dark: {
        dark: true,
        colors: {
          primary: '#3b9797',
          background: '#121212',
          surface: '#1e1e1e',
          delete: '#6b7280'
        }
      }
    }
  }
});