import { NextRequest, NextResponse } from "next/server";

export const dynamic = "force-dynamic";

const BACKEND_BASE = (process.env.BACKEND_INTERNAL_URL ?? "http://127.0.0.1:8080").replace(/\/+$/, "");

async function proxy(req: NextRequest, context: { params: Promise<{ path: string[] }> }) {
  const { path } = await context.params;
  const targetUrl = `${BACKEND_BASE}/api/v1/${path.join("/")}${req.nextUrl.search}`;

  const headers = new Headers();
  for (const key of ["authorization", "content-type", "accept", "x-request-id", "idempotency-key"]) {
    const val = req.headers.get(key);
    if (val) headers.set(key, val);
  }

  const init: RequestInit = {
    method: req.method,
    headers,
    cache: "no-store",
  };

  if (req.method !== "GET" && req.method !== "HEAD") {
    const body = await req.arrayBuffer();
    if (body.byteLength > 0) {
      init.body = body;
    }
  }

  try {
    const upstream = await fetch(targetUrl, init);
    const outHeaders = new Headers();
    for (const key of ["content-type", "content-disposition", "x-request-id"]) {
      const val = upstream.headers.get(key);
      if (val) outHeaders.set(key, val);
    }
    const payload = await upstream.arrayBuffer();
    return new NextResponse(payload, { status: upstream.status, headers: outHeaders });
  } catch {
    return NextResponse.json(
      {
        code: "BACKEND_UNREACHABLE",
        message: `Cannot reach backend API at ${BACKEND_BASE}. Make sure the Spring Boot backend is running on port 8080.`,
      },
      { status: 502 }
    );
  }
}

export { proxy as GET, proxy as POST, proxy as PUT, proxy as PATCH, proxy as DELETE, proxy as OPTIONS };
