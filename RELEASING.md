# Releasing LazySeq to Maven Central

Releases are published by the GitHub Actions workflow [`release.yml`](.github/workflows/release.yml)
through the Sonatype Central Portal (https://central.sonatype.com).

## One-time setup

1. **Central Portal account and namespace**
   - Sign in at https://central.sonatype.com.
   - Under *Namespaces*, add `de.endrullis` and verify it: the portal shows a verification key,
     which goes into a DNS TXT record of `endrullis.de`. Then click *Verify*.

2. **GPG key for signing**
   ```
   gpg --full-generate-key                      # RSA 4096, with a passphrase
   gpg --list-secret-keys --keyid-format long   # note the key ID
   gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
   gpg --armor --export-secret-keys <KEY_ID> > private-key.asc
   ```

3. **Portal user token**: *View Account* → *Generate User Token*. This gives a username and a password.

4. **GitHub repository secrets** (*Settings → Secrets and variables → Actions*):

   | Secret                   | Value                                  |
   |--------------------------|----------------------------------------|
   | `MAVEN_CENTRAL_USERNAME` | token username from step 3             |
   | `MAVEN_CENTRAL_PASSWORD` | token password from step 3             |
   | `GPG_PRIVATE_KEY`        | contents of `private-key.asc`          |
   | `MAVEN_GPG_PASSPHRASE`   | passphrase of the GPG key              |

   Delete `private-key.asc` afterwards.

## Publishing a release

1. Create a GitHub release with a tag such as `lazyseq-1.0.3` (or `v1.0.3`).
   The version is taken from the tag; the version in `pom.xml` does not matter.
2. The workflow builds, signs and uploads the artifacts. After validation they are published
   automatically and appear on Maven Central within about 30 minutes.
3. Bump the version in `pom.xml` to the next `-SNAPSHOT` version.
