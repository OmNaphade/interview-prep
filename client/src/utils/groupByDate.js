export function groupByDate(sessions) {
  const now = new Date()

  const today = new Date(now)
  today.setHours(0, 0, 0, 0)

  const yesterday = new Date(today)
  yesterday.setDate(today.getDate() - 1)

  const lastWeek = new Date(today)
  lastWeek.setDate(today.getDate() - 7)

  const groups = { Today: [], Yesterday: [], 'Last 7 days': [], Older: [] }

  for (const session of sessions) {
    const date = new Date(session.createdAt || session.updatedAt)
    if (date >= today) {
      groups['Today'].push(session)
    } else if (date >= yesterday) {
      groups['Yesterday'].push(session)
    } else if (date >= lastWeek) {
      groups['Last 7 days'].push(session)
    } else {
      groups['Older'].push(session)
    }
  }

  return groups
}
