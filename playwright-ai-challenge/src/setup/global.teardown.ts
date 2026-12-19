import fs from 'fs';
import path from 'path';

async function globalTeardown() {
  const storagePath = path.resolve(process.cwd(), 'storageState.json');
  if (fs.existsSync(storagePath)) {
    fs.unlinkSync(storagePath);
    console.log('[GlobalTeardown] storageState.json eliminado.');
  }
}

export default globalTeardown;