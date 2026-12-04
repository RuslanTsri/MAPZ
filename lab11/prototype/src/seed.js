export function createSeedData() {
  return {
    users: [
      { id: 'u-coach-1', email: 'coach@polissya.ztu.edu.ua', name: 'Олег Власенко', role: 'Тренер' },
      { id: 'u-athlete-1', email: 'tsymbalyuk@ztu.edu.ua', name: 'Руслан Цимбалюк', role: 'Спортсмен', playerId: 'p-1' }
    ],
    teams: [
      { id: 't-1', name: 'ФК «Полісся» U-19', category: 'Футбол · Спринт', coachEmail: 'coach@polissya.ztu.edu.ua' },
      { id: 't-2', name: 'ЖТДУ Легка атлетика', category: 'Університетська збірна', coachEmail: 'coach@polissya.ztu.edu.ua' }
    ],
    players: [
      { id: 'p-1', teamId: 't-1', fullName: 'Руслан Цимбалюк', number: 7, position: 'Вінгер' },
      { id: 'p-2', teamId: 't-1', fullName: 'Артем Ковальчук', number: 10, position: 'Півзахисник' },
      { id: 'p-3', teamId: 't-1', fullName: 'Максим Бондар', number: 4, position: 'Захисник' },
      { id: 'p-4', teamId: 't-2', fullName: 'Дмитро Мельник', number: 12, position: 'Спринтер 60м' },
      { id: 'p-5', teamId: 't-2', fullName: 'Олена Савченко', number: 15, position: 'Спринтер 30м' }
    ],
    sessions: [
      {
        id: 's-1',
        teamId: 't-1',
        title: 'Контрольний спринт 30м (зимовий збір)',
        testType: 'Спринт 30м (4 гейти)',
        date: '2026-12-03',
        status: 'Завершена',
        attempts: 3
      },
      {
        id: 's-2',
        teamId: 't-1',
        title: 'Тестування стартового прискорення',
        testType: 'Спринт 30м (4 гейти)',
        date: '2026-12-04',
        status: 'Вимірювання',
        attempts: 1
      }
    ],
    results: [
      {
        id: 'r-1',
        sessionId: 's-1',
        playerId: 'p-1',
        fullTime: 3.94,
        gates: [1.12, 2.04, 2.98, 3.94],
        is_best: true,
        synced: true,
        createdAt: '2026-12-03T10:15:00Z'
      },
      {
        id: 'r-2',
        sessionId: 's-1',
        playerId: 'p-2',
        fullTime: 4.08,
        gates: [1.18, 2.13, 3.11, 4.08],
        is_best: true,
        synced: true,
        createdAt: '2026-12-03T10:20:00Z'
      },
      {
        id: 'r-3',
        sessionId: 's-1',
        playerId: 'p-3',
        fullTime: 4.21,
        gates: [1.22, 2.21, 3.20, 4.21],
        is_best: true,
        synced: true,
        createdAt: '2026-12-03T10:25:00Z'
      },
      {
        id: 'r-4',
        sessionId: 's-2',
        playerId: 'p-1',
        fullTime: 4.02,
        gates: [1.15, 2.09, 3.05, 4.02],
        is_best: false,
        synced: true,
        createdAt: '2026-12-04T09:30:00Z'
      }
    ],
    ota: {
      currentVersion: '1.2.0',
      channel: 'production-ztu',
      lastCheckedAt: '2026-12-04T09:00:00Z',
      updateAvailable: false
    }
  };
}
