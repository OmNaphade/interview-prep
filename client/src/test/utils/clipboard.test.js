import { describe, it, expect, vi } from 'vitest'
import { copyToClipboard } from '../../utils/clipboard'

describe('copyToClipboard', () => {
  it('calls navigator.clipboard.writeText with the given text', async () => {
    const writeText = vi.fn().mockResolvedValue(undefined)
    Object.assign(navigator, { clipboard: { writeText } })

    await copyToClipboard('hello world', () => {}, () => {})

    expect(writeText).toHaveBeenCalledWith('hello world')
  })

  it('calls onSuccess when copy succeeds', async () => {
    const writeText = vi.fn().mockResolvedValue(undefined)
    Object.assign(navigator, { clipboard: { writeText } })
    const onSuccess = vi.fn()

    await copyToClipboard('text', onSuccess, () => {})

    expect(onSuccess).toHaveBeenCalled()
  })

  it('calls onError when copy fails', async () => {
    const error = new Error('Permission denied')
    const writeText = vi.fn().mockRejectedValue(error)
    Object.assign(navigator, { clipboard: { writeText } })
    const onError = vi.fn()

    copyToClipboard('text', () => {}, onError)
    // copyToClipboard doesn't return its promise chain, so flush microtasks manually
    await new Promise((resolve) => setTimeout(resolve, 0))

    expect(onError).toHaveBeenCalledWith(error)
  })
})
