export function useSponsorModal() {
  const isSponsorOpen = useState('echogarden-sponsor-open', () => false)

  const openSponsor = () => {
    isSponsorOpen.value = true
  }

  const closeSponsor = () => {
    isSponsorOpen.value = false
  }

  return { isSponsorOpen, openSponsor, closeSponsor }
}
