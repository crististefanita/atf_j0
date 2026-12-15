import path from 'node:path';

export const libraryDirectory = 'lib';
export const governancePackageDirectory = 'lib/atf-governance-kit';
export const governanceToolsDirectory = 'config/atf-governance-tools';
const binaryExtension = /\.(?:jar|pom)$/i;
const portable = /^[a-z0-9][a-z0-9._/-]*$/;
const mavenStem = /^(atf-[a-z][a-z0-9-]*?)-(\d[a-z0-9._-]*)$/;
const toolkitSuffix = /-tools(?:-loader\.mjs|\.zip)$/i;

export function isLibraryAsset(file) {
  return toolkitSuffix.test(file) || (binaryExtension.test(file)
    && (file.startsWith(libraryDirectory + '/') || file.startsWith(governanceToolsDirectory + '/')));
}

export function mavenIdentity(file) {
  const name = path.posix.basename(file).replace(binaryExtension, '').replace(/-(sources|javadoc)$/, '');
  const match = mavenStem.exec(name);
  return match && { artifact: match[1], version: match[2] };
}

export function toolkitDirectoryAllowed(directory) {
  return [libraryDirectory, governancePackageDirectory, governanceToolsDirectory].includes(directory);
}

export function libraryPathAllowed(file) {
  if (!portable.test(file)) return false;
  const directory = path.posix.dirname(file);
  if (binaryExtension.test(file)) {
    const identity = mavenIdentity(file);
    return directory === libraryDirectory
      || (identity !== null && directory === libraryDirectory + '/' + identity.artifact)
      || (directory === governanceToolsDirectory && identity?.artifact === 'atf-governance-kit');
  }
  return toolkitDirectoryAllowed(directory)
    && (directory !== governancePackageDirectory || path.posix.basename(file).startsWith('atf-governance-kit-'));
}
