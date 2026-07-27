export function topicProgress(items = []) {
  const steps = ['theory', 'coding', 'interview', 'roadmap']
  const done = steps.filter(
    (step) => items.some((item) => item.stepName === step && item.status === 'done')
  ).length
  return Math.round((done / steps.length) * 100)
}
