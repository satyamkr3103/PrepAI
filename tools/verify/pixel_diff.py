import zlib
import struct
import os
import sys

def read_png(path):
    with open(path, 'rb') as f:
        data = f.read()
    if data[:8] != b'\x89PNG\r\n\x1a\n':
        raise ValueError(f"File {path} is not a valid PNG")
    pos = 8
    width = height = None
    color_type = bit_depth = None
    idat = []
    while pos < len(data):
        length, chunk_type = struct.unpack('!I4s', data[pos:pos+8])
        pos += 8
        chunk_data = data[pos:pos+length]
        pos += length + 4
        if chunk_type == b'IHDR':
            width, height, bit_depth, color_type, comp, filt, interlace = struct.unpack('!IIBBBBB', chunk_data)
            if interlace != 0:
                raise ValueError('Interlaced PNG not supported')
        elif chunk_type == b'IDAT':
            idat.append(chunk_data)
        elif chunk_type == b'IEND':
            break
    raw = zlib.decompress(b''.join(idat))
    bpp = 4 if color_type == 6 else (3 if color_type == 2 else 1)
    stride = width * bpp
    recon = bytearray(height * stride)

    def paeth_predictor(a, b, c):
        p = a + b - c
        pa = abs(p - a)
        pb = abs(p - b)
        pc = abs(p - c)
        if pa <= pb and pa <= pc:
            return a
        elif pb <= pc:
            return b
        else:
            return c

    raw_pos = 0
    recon_pos = 0
    for r in range(height):
        filter_type = raw[raw_pos]
        raw_pos += 1
        line = raw[raw_pos:raw_pos+stride]
        raw_pos += stride
        prior_pos = recon_pos - stride if r > 0 else -1

        for c in range(stride):
            filt_val = line[c]
            left = recon[recon_pos + c - bpp] if c >= bpp else 0
            up = recon[prior_pos + c] if prior_pos >= 0 else 0
            up_left = recon[prior_pos + c - bpp] if prior_pos >= 0 and c >= bpp else 0

            if filter_type == 0:
                val = filt_val
            elif filter_type == 1:
                val = (filt_val + left) & 0xFF
            elif filter_type == 2:
                val = (filt_val + up) & 0xFF
            elif filter_type == 3:
                val = (filt_val + ((left + up) // 2)) & 0xFF
            elif filter_type == 4:
                val = (filt_val + paeth_predictor(left, up, up_left)) & 0xFF
            else:
                raise ValueError(f"Unknown filter type {filter_type}")
            recon[recon_pos + c] = val
        recon_pos += stride
    return width, height, bpp, recon

def compare_images(path1, path2):
    w1, h1, bpp1, data1 = read_png(path1)
    w2, h2, bpp2, data2 = read_png(path2)
    if (w1, h1) != (w2, h2):
        raise ValueError(f"Image dimensions differ: {path1}=({w1}x{h1}), {path2}=({w2}x{h2})")
    if bpp1 != bpp2:
        raise ValueError(f"Bytes per pixel differ: {path1}={bpp1}, {path2}={bpp2}")

    stride = w1 * bpp1
    diff_pixels = 0
    total_pixels = w1 * h1
    for i in range(0, len(data1), bpp1):
        if data1[i:i+bpp1] != data2[i:i+bpp1]:
            diff_pixels += 1
    diff_pct = (diff_pixels * 100.0) / total_pixels
    return w1, h1, total_pixels, diff_pixels, diff_pct

def main():
    if len(sys.argv) == 2 and sys.argv[1] == '--parity':
        parity_dir = 'build-snapshots/parity'
        if not os.path.exists(parity_dir):
            print(f"Parity directory {parity_dir} does not exist.")
            sys.exit(1)
        screens = [
            ("Dashboard", "dashboard"),
            ("Practice", "practice"),
            ("Analytics", "analytics"),
            ("Past Attempts", "past-attempts"),
            ("Review", "review"),
            ("Results", "results"),
            ("Settings", "settings"),
            ("Mock Interview", "mock-interview")
        ]
        print(f"{'Screen':<16} | {'Dimensions':<11} | {'Total Pixels':<12} | {'Diff Pixels':<11} | {'Diff %':<7}")
        print("-" * 65)
        for name, slug in screens:
            f1 = os.path.join(parity_dir, f"{slug}-fresh-dark.png")
            f2 = os.path.join(parity_dir, f"{slug}-toggled-dark.png")
            if os.path.exists(f1) and os.path.exists(f2):
                w, h, total, diff, pct = compare_images(f1, f2)
                print(f"{name:<16} | {w}x{h:<6} | {total:<12} | {diff:<11} | {pct:.2f}%")
            else:
                print(f"{name:<16} | MISSING FILES")
        
        print("\n=== CONTROLS ===")
        c_dark = os.path.join(parity_dir, "control-dashboard-fresh-dark.png")
        c_light = os.path.join(parity_dir, "control-dashboard-fresh-light.png")
        c_token = os.path.join(parity_dir, "control-dashboard-token-changed.png")
        if os.path.exists(c_dark) and os.path.exists(c_light) and os.path.exists(c_token):
            w, h, total, diff_c1, pct_c1 = compare_images(c_dark, c_dark)
            print(f"Control 1 (fresh dark vs fresh dark)     : {diff_c1} / {total} ({pct_c1:.2f}%)")
            w, h, total, diff_c2, pct_c2 = compare_images(c_dark, c_light)
            print(f"Control 2 (fresh dark vs fresh light)    : {diff_c2} / {total} ({pct_c2:.2f}%)")
            w, h, total, diff_c3, pct_c3 = compare_images(c_dark, c_token)
            print(f"Control 3 (fresh dark vs token changed)  : {diff_c3} / {total} ({pct_c3:.2f}%)")
        return

    if len(sys.argv) < 3:
        print("Usage: py tools/verify/pixel_diff.py <image1.png> <image2.png>")
        print("       py tools/verify/pixel_diff.py --parity")
        sys.exit(1)
    p1 = sys.argv[1]
    p2 = sys.argv[2]
    try:
        w, h, total, diff, pct = compare_images(p1, p2)
        print(f"Comparison: {p1} vs {p2}")
        print(f"Dimensions: {w} x {h}")
        print(f"Total pixels: {total}")
        print(f"Differing pixels: {diff} ({pct:.2f}%)")
    except Exception as e:
        print(f"Error: {e}")
        sys.exit(2)

if __name__ == '__main__':
    main()
