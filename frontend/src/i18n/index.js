import { createI18n } from 'vue-i18n'
import en from './en.js'
import zh from './zh.js'
import zhTW from './zh-TW.js'
import ja from './ja.js'
import ko from './ko.js'

const savedLocale = localStorage.getItem('crm-locale') || 'en'

const i18n = createI18n({
  legacy: false,
  locale: savedLocale,
  fallbackLocale: 'en',
  messages: { en, zh, 'zh-TW': zhTW, ja, ko },
})

export default i18n
