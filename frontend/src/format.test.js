import { describe, expect, it } from 'vitest';
import { slaLabel, statusLabel } from './format.js';

describe('statusLabel', () => {
  it('labels known statuses', () => {
    expect(statusLabel('IN_PROGRESS')).toBe('In progress');
  });
  it('passes unknown statuses through', () => {
    expect(statusLabel('X')).toBe('X');
  });
});

describe('slaLabel', () => {
  it('flags breached tickets', () => {
    expect(slaLabel({ slaBreached: true })).toBe('Breached');
  });
});
